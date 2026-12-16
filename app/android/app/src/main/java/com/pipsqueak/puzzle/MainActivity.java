package com.pipsqueak.puzzle;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android makes a web page's text bigger with the phone's font size, which would break the game's screens (they're
        // made to fit without scrolling). The iPhone app doesn't do that either.
        if (getBridge() != null) getBridge().getWebView().getSettings().setTextZoom(100);
    }
}
