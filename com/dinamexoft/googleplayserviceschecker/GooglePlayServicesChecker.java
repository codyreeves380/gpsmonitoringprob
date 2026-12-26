package com.dinamexoft.googleplayserviceschecker;

import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.common.GoogleApiAvailability;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GooglePlayServicesChecker extends CordovaPlugin {
    private static final String APPTAG = "GooglePlayServicesChecker";

    @Override // org.apache.cordova.CordovaPlugin
    public boolean execute(String str, JSONArray jSONArray, CallbackContext callbackContext) throws JSONException {
        if (str.equals("check")) {
            Log.i(APPTAG, "checkPlayServices");
            JSONObject jSONObject = new JSONObject();
            if (GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this.f5cordova.getContext()) != 0) {
                jSONObject.put(NotificationCompat.CATEGORY_STATUS, false);
            } else {
                jSONObject.put(NotificationCompat.CATEGORY_STATUS, true);
            }
            callbackContext.success(jSONObject);
            return true;
        }
        callbackContext.error("Method not allowed");
        return false;
    }
}
