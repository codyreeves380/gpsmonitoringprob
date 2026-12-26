package com.capacitorjs.plugins.browser;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import com.getcapacitor.Logger;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.util.WebColor;
import com.google.android.gms.common.internal.ImagesContract;

/* JADX INFO: loaded from: classes.dex */
@CapacitorPlugin(name = "Browser")
public class BrowserPlugin extends Plugin {
    private Browser implementation;

    @Override // com.getcapacitor.Plugin
    public void load() {
        Browser browser = new Browser(getContext());
        this.implementation = browser;
        browser.setBrowserEventListener(new Browser.BrowserEventListener() { // from class: com.capacitorjs.plugins.browser.BrowserPlugin$$ExternalSyntheticLambda0
            @Override // com.capacitorjs.plugins.browser.Browser.BrowserEventListener
            public final void onBrowserEvent(int i) {
                this.f$0.onBrowserEvent(i);
            }
        });
    }

    @PluginMethod
    public void open(PluginCall pluginCall) {
        Integer numValueOf;
        String string = pluginCall.getString(ImagesContract.URL);
        if (string == null) {
            pluginCall.reject("Must provide a URL to open");
            return;
        }
        if (string.isEmpty()) {
            pluginCall.reject("URL must not be empty");
            return;
        }
        try {
            Uri uri = Uri.parse(string);
            String string2 = pluginCall.getString("toolbarColor");
            if (string2 != null) {
                try {
                    numValueOf = Integer.valueOf(WebColor.parseColor(string2));
                } catch (IllegalArgumentException unused) {
                    Logger.error(getLogTag(), "Invalid color provided for toolbarColor. Using default", null);
                    numValueOf = null;
                }
            } else {
                numValueOf = null;
            }
            try {
                this.implementation.open(uri, numValueOf);
                pluginCall.resolve();
            } catch (ActivityNotFoundException e) {
                Logger.error(getLogTag(), e.getLocalizedMessage(), null);
                pluginCall.reject("Unable to display URL");
            }
        } catch (Exception e2) {
            pluginCall.reject(e2.getLocalizedMessage());
        }
    }

    @PluginMethod
    public void close(PluginCall pluginCall) {
        pluginCall.unimplemented();
    }

    @Override // com.getcapacitor.Plugin
    protected void handleOnResume() {
        if (this.implementation.bindService()) {
            return;
        }
        Logger.error(getLogTag(), "Error binding to custom tabs service", null);
    }

    @Override // com.getcapacitor.Plugin
    protected void handleOnPause() {
        this.implementation.unbindService();
    }

    void onBrowserEvent(int i) {
        if (i == 1) {
            notifyListeners("browserPageLoaded", null);
        } else {
            if (i != 2) {
                return;
            }
            notifyListeners("browserFinished", null);
        }
    }
}
