package com.pipsqueak.puzzle.plugin;

import android.os.Build;
import android.view.HapticFeedbackConstants;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.telemetrydeck.sdk.TelemetryDeck;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

// The app's own native code on Android (docs/APP_STORE.md, "Android"). The game calls it through js/native.js.
//   haptic({ kind })             place, snap or win, with the phone's own touch feedback (so its setting is followed)
//   signal({ name, params, test }) one anonymous level stat (TelemetryDeck), the same as on the iPhone
//   "back" event, leave()        the back button or gesture: the game decides what it does, and calls leave to go
// The store, ads and achievements (purchase, adsShow, achievements...) aren't here yet. js/native.js looks for those
// methods, so without them the game leaves their buttons out. Progress backup needs no code: Android's Auto Backup
// (backup_rules.xml in the app) does what cloudRead and cloudWrite do on the iPhone.
@CapacitorPlugin(name = "Pipsqueak")
public class PipsqueakNativePlugin extends Plugin {

    private boolean statsReady = false;

    @Override
    public void load() {
        getActivity()
            .getOnBackPressedDispatcher()
            .addCallback(
                getActivity(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        // before the game has loaded (or if it couldn't), Back just leaves
                        if (hasListeners("back")) notifyListeners("back", new JSObject());
                        else getActivity().moveTaskToBack(true);
                    }
                }
            );
    }

    // the game has started (the last thing it does before it shows the home screen is ask for the back button)
    public boolean started() {
        return hasListeners("back");
    }

    @PluginMethod
    public void leave(PluginCall call) {
        getActivity().runOnUiThread(() -> getActivity().moveTaskToBack(true));
        call.resolve();
    }

    @PluginMethod
    public void haptic(PluginCall call) {
        boolean newer = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;
        int kind = switch (call.getString("kind", "")) {
            case "place" -> HapticFeedbackConstants.VIRTUAL_KEY;
            case "snap" -> HapticFeedbackConstants.LONG_PRESS;
            case "win" -> newer ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.LONG_PRESS;
            default -> -1;
        };
        if (kind != -1) getActivity().runOnUiThread(() -> getBridge().getWebView().performHapticFeedback(kind));
        call.resolve();
    }

    @PluginMethod
    public void signal(PluginCall call) {
        call.resolve();
        String name = call.getString("name");
        // the app's TelemetryDeck ID is in capacitor.config.json (plugins.Pipsqueak.statsAppId); no ID, no stats
        String appID = getConfig().getString("statsAppId", "");
        if (name == null || appID == null || appID.isEmpty()) return;
        Map<String, String> params = new HashMap<>();
        JSObject given = call.getObject("params", new JSObject());
        for (Iterator<String> keys = given.keys(); keys.hasNext(); ) {
            String key = keys.next();
            params.put(key, String.valueOf(given.opt(key)));
        }
        boolean test = Boolean.TRUE.equals(call.getBoolean("test", false));
        getActivity().runOnUiThread(() -> {
            if (!statsReady) {
                TelemetryDeck.Companion.start(getContext().getApplicationContext(), new TelemetryDeck.Builder().appID(appID).testMode(test));
                statsReady = true;
            }
            TelemetryDeck.Companion.signal(name, params, null, null);
        });
    }
}
