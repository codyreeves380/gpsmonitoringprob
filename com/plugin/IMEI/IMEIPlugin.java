package com.plugin.IMEI;

import android.provider.Settings;
import android.telephony.TelephonyManager;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;

/* JADX INFO: loaded from: classes.dex */
public class IMEIPlugin extends CordovaPlugin {
    @Override // org.apache.cordova.CordovaPlugin
    public boolean execute(String str, JSONArray jSONArray, CallbackContext callbackContext) {
        String uniqueID;
        PluginResult.Status status = PluginResult.Status.OK;
        if (str.equals("get")) {
            uniqueID = getUniqueID();
        } else {
            status = PluginResult.Status.INVALID_ACTION;
            uniqueID = "";
        }
        callbackContext.sendPluginResult(new PluginResult(status, uniqueID));
        return true;
    }

    public String getUniqueID() {
        TelephonyManager telephonyManager = (TelephonyManager) this.f5cordova.getActivity().getSystemService("phone");
        if (telephonyManager.getDeviceId() != null) {
            return telephonyManager.getDeviceId();
        }
        return Settings.Secure.getString(this.f5cordova.getActivity().getApplicationContext().getContentResolver(), "android_id");
    }
}
