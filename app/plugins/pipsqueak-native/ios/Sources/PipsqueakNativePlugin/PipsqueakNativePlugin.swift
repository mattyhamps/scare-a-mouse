import Capacitor
import GameKit
import GoogleMobileAds
import StoreKit
import TelemetryDeck
import UserMessagingPlatform

// The app's own native code (docs/APP_STORE.md, step 3). The game calls it through js/native.js, which does nothing
// on the website.
//   achievements({ ids })        Game Center: unlocks every achievement in ids that isn't unlocked yet. The game
//                                works them out from saved progress, so it simply sends the whole list each time.
//                                The first call signs in to Game Center (Apple shows its own sheet if needed).
//   signal({ name, params, test }) one anonymous level stat (TelemetryDeck). test: a test build's stats, kept apart.
//   In-app purchases (StoreKit 2, docs/APP_STORE.md step 4): products, purchase, finish, owned, restore, and start,
//   which sends each transaction that arrives on its own as a "transaction" event. The game gives a purchase, saves
//   it, and only then calls finish, so a purchase is never lost if the app closes half way. redeem shows Apple's
//   sheet for an offer code (Matt, 14 December 2026); a redeemed code arrives as a transaction like any other.
//   Rewarded ads (AdMob, docs/APP_STORE.md step 5): adsStart, adsShow, adsPrivacy. Only ever shown when the player
//   taps "Watch an ad", always non-personalized and only ads rated for general audiences.
//   Progress in the player's own iCloud (iCloud key-value storage, Matt, 14 December 2026): cloudRead, cloudWrite,
//   and a "cloudChange" event when another device changes it. js/native.js decides what to keep (it merges); this
//   only reads and writes the "cm_" keys as text. Without iCloud the store just stays on the phone, with no error.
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
        CAPPluginMethod(name: "unfinished", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "redeem", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "adsStart", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "adsShow", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "adsPrivacy", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "cloudRead", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "cloudWrite", returnType: CAPPluginReturnPromise)
    ]

    // Listen for iCloud changes from the start, as Apple asks: a change that arrives before the game listens is kept
    // for it (retainUntilConsumed), such as a new install's first download of the player's progress.
    override public func load() {
        let store = NSUbiquitousKeyValueStore.default
        NotificationCenter.default.addObserver(self, selector: #selector(cloudChanged(_:)),
                                               name: NSUbiquitousKeyValueStore.didChangeExternallyNotification, object: store)
        store.synchronize()
    }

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

    // Apple's sheet for redeeming an offer code (the Daily pass given away free), on the game's own window. It answers
    // once the sheet closes; what was redeemed comes through Transaction.updates (start, above) like any purchase, so
    // the game gives it once and saves it before it's finished. Before iOS 16.3: { available: false }.
    @objc func redeem(_ call: CAPPluginCall) {
        Task { @MainActor in
            guard #available(iOS 16.3, *), let scene = self.bridge?.viewController?.view.window?.windowScene else {
                call.resolve(["available": false]); return
            }
            do { try await AppStore.presentOfferCodeRedeemSheet(in: scene); call.resolve(["available": true]) }
            catch { call.resolve(["available": true, "failed": true]) }
        }
    }

    @MainActor private func send(_ t: Transaction) {
        guard t.revocationDate == nil else { return }
        waitingToFinish[String(t.id)] = t
        notifyListeners("transaction", data: txnData(t), retainUntilConsumed: true)
    }

    // ---- Rewarded ads (AdMob) ----

    // Google's own test ad: test builds never show real ads (tapping your own real ads breaks AdMob's rules)
    private static let testAdUnit = "ca-app-pub-3940256099942544/1712485313"
    private var adsStarting: Task<Void, Never>? = nil
    private var adsReady = false                 // Google's SDK started, with consent where it's needed
    private var adUnit = ""
    private var rewarded: RewardedAd? = nil      // the next ad, loaded ahead so it shows at once
    private var loadingAd = false
    private var adWaiters: [() -> Void] = []     // calls waiting for an ad to finish loading
    private var showing: CAPPluginCall? = nil
    private var earned = false

    // Starts ads once (later calls just wait for the first): Google's consent screen first, where the law asks for it
    // (the UK, say; Google decides where), then the SDK, then the first ad loads. test: a test build.
    @objc func adsStart(_ call: CAPPluginCall) {
        let test = call.getBool("test") ?? false
        Task { @MainActor in
            if self.adsStarting == nil { self.adsStarting = Task { @MainActor in await self.startAds(test: test) } }
            await self.adsStarting?.value
            call.resolve(self.adsInfo())
        }
    }

    @MainActor private func startAds(test: Bool) async {
        adUnit = test ? Self.testAdUnit : (getConfig().getString("rewardedAdUnit") ?? "")
        guard !adUnit.isEmpty else { return }
        // only ads rated for general audiences (Matt, 10 December 2026)
        MobileAds.shared.requestConfiguration.maxAdContentRating = GADMaxAdContentRating.general
        await withCheckedContinuation { (done: CheckedContinuation<Void, Never>) in
            ConsentInformation.shared.requestConsentInfoUpdate(with: RequestParameters()) { _ in done.resume() }
        }
        if let vc = bridge?.viewController { try? await ConsentForm.loadAndPresentIfRequired(from: vc) }
        guard ConsentInformation.shared.canRequestAds else { return }
        MobileAds.shared.start(completionHandler: nil)
        adsReady = true
        loadAd()
    }

    private func adsInfo() -> [String: Any] {
        ["ready": adsReady, "privacy": ConsentInformation.shared.privacyOptionsRequirementStatus == .required]
    }

    @MainActor private func loadAd() {
        guard adsReady, rewarded == nil, !loadingAd else { return }
        loadingAd = true
        // non-personalized: no ad tracking at all (Matt, 10 December 2026)
        let request = Request()
        let extras = Extras()
        extras.additionalParameters = ["npa": "1"]
        request.register(extras)
        RewardedAd.load(with: adUnit, request: request) { [weak self] ad, _ in
            DispatchQueue.main.async {
                guard let self = self else { return }
                self.loadingAd = false
                if let ad = ad { ad.fullScreenContentDelegate = self; self.rewarded = ad }
                let waiting = self.adWaiters; self.adWaiters = []
                waiting.forEach { $0() }
            }
        }
    }

    // waits up to `seconds` for an ad that's still loading
    @MainActor private func waitForAd(seconds: Double) async {
        if rewarded != nil { return }
        loadAd()
        guard loadingAd else { return }
        await withCheckedContinuation { (done: CheckedContinuation<Void, Never>) in
            var resumed = false
            let finish = { if !resumed { resumed = true; done.resume() } }
            adWaiters.append(finish)
            DispatchQueue.main.asyncAfter(deadline: .now() + seconds) { finish() }
        }
    }

    // Shows one rewarded ad: { result: 'rewarded' (watched to the end), 'closed' (closed early, no reward),
    // 'noad' (none to show right now) or 'off' (ads not started: no consent, or no ad unit) }
    @objc func adsShow(_ call: CAPPluginCall) {
        Task { @MainActor in
            guard self.adsReady else { call.resolve(["result": "off"]); return }
            await self.waitForAd(seconds: 8)
            guard self.showing == nil, let ad = self.rewarded, let vc = self.bridge?.viewController else {
                call.resolve(["result": "noad"]); return
            }
            self.rewarded = nil
            self.earned = false
            self.showing = call
            ad.present(from: vc) { [weak self] in self?.earned = true }
        }
    }

    // Google's privacy options form (where the consent screen was shown), from the game's settings
    @objc func adsPrivacy(_ call: CAPPluginCall) {
        Task { @MainActor in
            if let vc = self.bridge?.viewController { try? await ConsentForm.presentPrivacyOptionsForm(from: vc) }
            // the answer may have changed: start ads now if they're allowed, and say what's what
            if !self.adsReady && ConsentInformation.shared.canRequestAds && !self.adUnit.isEmpty {
                MobileAds.shared.start(completionHandler: nil); self.adsReady = true; self.loadAd()
            }
            call.resolve(self.adsInfo())
        }
    }

    private func endShow(_ result: String) {
        DispatchQueue.main.async {
            self.showing?.resolve(["result": result]); self.showing = nil
            self.loadAd()   // the next one, ready for next time
        }
    }
}

extension PipsqueakNativePlugin: FullScreenContentDelegate {
    public func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) { endShow(earned ? "rewarded" : "closed") }
    public func ad(_ ad: FullScreenPresentingAd, didFailToPresentFullScreenContentWithError error: Error) { endShow("noad") }
}

// ---- Progress in iCloud (iCloud key-value storage) ----

extension PipsqueakNativePlugin {

    // Every "cm_" value saved in the player's iCloud (or in the phone's own copy of it, without iCloud), as text.
    @objc func cloudRead(_ call: CAPPluginCall) {
        let store = NSUbiquitousKeyValueStore.default
        store.synchronize()
        var values: [String: String] = [:]
        for (k, v) in store.dictionaryRepresentation where k.hasPrefix("cm_") { if let s = v as? String { values[k] = s } }
        call.resolve(["values": values])
    }

    // Saves the values given ({ key: text }); iCloud sends them on when it can.
    @objc func cloudWrite(_ call: CAPPluginCall) {
        let store = NSUbiquitousKeyValueStore.default
        for (k, v) in call.getObject("values") ?? [:] where k.hasPrefix("cm_") { if let s = v as? String { store.set(s, forKey: k) } }
        store.synchronize()
        call.resolve()
    }

    @objc func cloudChanged(_ note: Notification) {
        let reason = note.userInfo?[NSUbiquitousKeyValueStoreChangeReasonKey] as? Int ?? -1
        // over iCloud's limit (1 MB): nothing new arrived; the game's own copy stays as it is
        if reason == NSUbiquitousKeyValueStoreQuotaViolationChange { return }
        notifyListeners("cloudChange", data: ["reason": reason], retainUntilConsumed: true)
    }
}
