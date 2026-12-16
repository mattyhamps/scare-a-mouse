package com.pipsqueak.puzzle;

import android.os.Bundle;
import android.os.SystemClock;
import androidx.core.splashscreen.SplashScreen;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.PluginHandle;
import com.pipsqueak.puzzle.plugin.PipsqueakNativePlugin;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Pip stays up until the game has started, so its half-built page never shows (5 seconds at most)
        long until = SystemClock.uptimeMillis() + 5000;
        SplashScreen.installSplashScreen(this).setKeepOnScreenCondition(() -> !gameStarted() && SystemClock.uptimeMillis() < until);
        super.onCreate(savedInstanceState);
        // Android makes a web page's text bigger with the phone's font size, which would break the game's screens (they're
        // made to fit without scrolling). The iPhone app doesn't do that either.
        if (getBridge() != null) getBridge().getWebView().getSettings().setTextZoom(100);
    }

    private boolean gameStarted() {
        PluginHandle plugin = getBridge() == null ? null : getBridge().getPlugin("Pipsqueak");
        return plugin != null && ((PipsqueakNativePlugin) plugin.getInstance()).started();
    }
}
