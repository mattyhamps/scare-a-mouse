import Capacitor
import GameKit
import StoreKit
import TelemetryDeck

// The app's own native code (docs/APP_STORE.md, step 3). The game calls it through js/native.js, which does nothing
// on the website.
//   achievements({ ids })        Game Center: unlocks every achievement in ids that isn't unlocked yet. The game
//                                works them out from saved progress, so it simply sends the whole list each time.
//                                The first call signs in to Game Center (Apple shows its own sheet if needed).
//   signal({ name, params, test }) one anonymous level stat (TelemetryDeck). test: a test build's stats, kept apart.
//   In-app purchases (StoreKit 2, docs/APP_STORE.md step 4): products, purchase, finish, owned, restore, and start,
//   which sends each transaction that arrives on its own as a "transaction" event. The game gives a purchase, saves
//   it, and only then calls finish, so a purchase is never lost if the app closes half way.
@objc(PipsqueakNativePlugin)
public class PipsqueakNativePlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "PipsqueakNativePlugin"
    public let jsName = "Pipsqueak"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "achievements", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "signal", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "products", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "purchase", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "finish", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "owned", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "restore", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "start", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "unfinished", returnType: CAPPluginReturnPromise)
    ]

    // ---- Game Center ----

    private enum SignIn { case notAsked, asking, done, failed }
    private var signIn = SignIn.notAsked
    private var waiting: [String] = []          // achievements sent while signing in
    private var unlocked: Set<String>? = nil    // what Game Center already has, loaded once after signing in

    @objc func achievements(_ call: CAPPluginCall) {
        let ids = (call.getArray("ids") as? [String]) ?? []
        call.resolve()
        DispatchQueue.main.async {
            switch self.signIn {
            case .done: self.report(ids)
            case .failed: break                 // not signed in this time: they're sent again next launch
            case .asking: self.waiting = ids
            case .notAsked: self.waiting = ids; self.startSignIn()
            }
        }
    }

    private func startSignIn() {
        signIn = .asking
        GKLocalPlayer.local.authenticateHandler = { [weak self] viewController, error in
            guard let self = self else { return }
            if let vc = viewController {
                // Apple's own sign-in sheet; when it closes this handler runs again with the result
                self.bridge?.viewController?.present(vc, animated: true)
                return
            }
            if GKLocalPlayer.local.isAuthenticated {
                self.signIn = .done
                self.report(self.waiting); self.waiting = []
            } else {
                self.signIn = .failed
            }
            _ = error
        }
    }

    private func report(_ ids: [String]) {
        guard !ids.isEmpty else { return }
        guard let have = unlocked else {
            GKAchievement.loadAchievements { [weak self] list, _ in
                DispatchQueue.main.async {
                    guard let self = self else { return }
                    self.unlocked = Set((list ?? []).filter { $0.isCompleted }.map { $0.identifier })
                    self.report(ids)
                }
            }
            return
        }
        let new = ids.filter { !have.contains($0) }
        guard !new.isEmpty else { return }
        let list = new.map { id -> GKAchievement in
            let a = GKAchievement(identifier: id)
            a.percentComplete = 100
            a.showsCompletionBanner = true
            return a
        }
        unlocked = have.union(new)
        GKAchievement.report(list) { [weak self] error in
            // not sent (offline, say): forget them, so the next call tries again
            if error != nil { DispatchQueue.main.async { self?.unlocked?.subtract(new) } }
        }
    }

    // ---- Level stats (TelemetryDeck) ----

    private var statsReady = false

    @objc func signal(_ call: CAPPluginCall) {
        call.resolve()
        guard let name = call.getString("name") else { return }
        let test = call.getBool("test") ?? false
        let params = (call.getObject("params") ?? [:]).reduce(into: [String: String]()) { out, kv in out[kv.key] = "\(kv.value)" }
        DispatchQueue.main.async {
            if !self.statsReady {
                // the app's TelemetryDeck ID is in capacitor.config.json (plugins.Pipsqueak.statsAppId); no ID, no stats
                guard let appID = self.getConfig().getString("statsAppId"), !appID.isEmpty else { return }
                var config = TelemetryDeck.Config(appID: appID)
                config.testMode = test
                TelemetryDeck.initialize(config: config)
                self.statsReady = true
            }
            TelemetryDeck.signal(name, parameters: params)
        }
    }

    // ---- In-app purchases (StoreKit 2) ----

    private var loaded: [String: Product] = [:]          // products by ID, once fetched
    private var waitingToFinish: [String: Transaction] = [:]   // given to the game, not finished yet, by transaction ID
    private var updates: Task<Void, Never>? = nil

    private func txnData(_ t: Transaction) -> [String: Any] { ["id": String(t.id), "product": t.productID] }

    @objc func products(_ call: CAPPluginCall) {
        let ids = (call.getArray("ids") as? [String]) ?? []
        Task { @MainActor in
            do {
                let list = try await Product.products(for: ids)
                for p in list { self.loaded[p.id] = p }
                call.resolve(["products": list.map { ["id": $0.id, "price": $0.displayPrice] }])
            } catch { call.reject("products failed") }
        }
    }

    @objc func purchase(_ call: CAPPluginCall) {
        guard let id = call.getString("id") else { call.resolve(["status": "failed"]); return }
        Task { @MainActor in
            do {
                var product = self.loaded[id]
                if product == nil { product = try await Product.products(for: [id]).first }
                guard let p = product else { call.resolve(["status": "failed"]); return }
                // Apple's purchase sheet tied to the game's own window (iOS 17 and later): without it, opening a
                // password manager to sign in made the sheet give up as if cancelled (Matt, build 11)
                let result: Product.PurchaseResult
                if #available(iOS 17.0, *), let scene = self.bridge?.viewController?.view.window?.windowScene {
                    result = try await p.purchase(confirmIn: scene)
                } else {
                    result = try await p.purchase()
                }
                switch result {
                case .success(let result):
                    guard case .verified(let t) = result else { call.resolve(["status": "failed"]); return }
                    self.waitingToFinish[String(t.id)] = t
                    call.resolve(["status": "purchased", "txn": self.txnData(t)])
                case .pending: call.resolve(["status": "pending"])
                case .userCancelled: call.resolve(["status": "cancelled"])
                @unknown default: call.resolve(["status": "failed"])
                }
            } catch { call.resolve(["status": "failed"]) }
        }
    }

    @objc func finish(_ call: CAPPluginCall) {
        guard let id = call.getString("id") else { call.resolve(); return }
        Task { @MainActor in
            if let t = self.waitingToFinish.removeValue(forKey: id) { await t.finish() }
            else {
                // given in an earlier launch: find it among the unfinished ones
                for await r in Transaction.unfinished { if case .verified(let t) = r, String(t.id) == id { await t.finish() } }
            }
            call.resolve()
        }
    }

    // the one-time products owned now (the Daily pass, a kit with the pass): never a kit's items, only its pass
    private func ownedIDs() async -> [String] {
        var ids: [String] = []
        for await r in Transaction.currentEntitlements { if case .verified(let t) = r, t.revocationDate == nil { ids.append(t.productID) } }
        return ids
    }

    @objc func owned(_ call: CAPPluginCall) { Task { @MainActor in call.resolve(["ids": await self.ownedIDs()]) } }

    @objc func restore(_ call: CAPPluginCall) {
        Task { @MainActor in
            do { try await AppStore.sync() } catch { call.reject("restore failed"); return }
            call.resolve(["ids": await self.ownedIDs()])
        }
    }

    // Transactions that arrive on their own: ones not finished last time, then any that come later (Ask to Buy, a
    // purchase confirmed while the app was closed, a purchase made on another device of the same account).
    @objc func start(_ call: CAPPluginCall) {
        call.resolve()
        guard updates == nil else { return }
        updates = Task { @MainActor in
            for await r in Transaction.unfinished { if case .verified(let t) = r { self.send(t) } }
            for await r in Transaction.updates { if case .verified(let t) = r { self.send(t) } }
        }
    }

    // Looks again for transactions not finished yet: one Apple finished after the purchase sheet gave up here (the
    // player went to a password manager to sign in, say). The game gives each one only once.
    @objc func unfinished(_ call: CAPPluginCall) {
        Task { @MainActor in
            for await r in Transaction.unfinished { if case .verified(let t) = r { self.send(t) } }
            call.resolve()
        }
    }

    @MainActor private func send(_ t: Transaction) {
        guard t.revocationDate == nil else { return }
        waitingToFinish[String(t.id)] = t
        notifyListeners("transaction", data: txnData(t), retainUntilConsumed: true)
    }
}
