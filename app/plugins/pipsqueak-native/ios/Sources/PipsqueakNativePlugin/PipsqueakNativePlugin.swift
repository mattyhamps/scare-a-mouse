import Capacitor
import GameKit
import TelemetryDeck

// The app's own native code (docs/APP_STORE.md, step 3). The game calls it through js/native.js, which does nothing
// on the website.
//   achievements({ ids })        Game Center: unlocks every achievement in ids that isn't unlocked yet. The game
//                                works them out from saved progress, so it simply sends the whole list each time.
//                                The first call signs in to Game Center (Apple shows its own sheet if needed).
//   signal({ name, params, test }) one anonymous level stat (TelemetryDeck). test: a test build's stats, kept apart.
@objc(PipsqueakNativePlugin)
public class PipsqueakNativePlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "PipsqueakNativePlugin"
    public let jsName = "Pipsqueak"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "achievements", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "signal", returnType: CAPPluginReturnPromise)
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
}
