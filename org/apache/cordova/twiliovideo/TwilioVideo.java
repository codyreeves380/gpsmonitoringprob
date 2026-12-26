package org.apache.cordova.twiliovideo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaInterface;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CordovaWebView;
import org.apache.cordova.LOG;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class TwilioVideo extends CordovaPlugin {
    public static final String[] PERMISSIONS_REQUIRED = {"android.permission.CAMERA", "android.permission.RECORD_AUDIO"};
    private static final int PERMISSIONS_REQUIRED_REQUEST_CODE = 1;
    public static final String TAG = "TwilioPlugin";
    private CallbackContext callbackContext;
    private CallConfig config = new CallConfig();

    /* JADX INFO: renamed from: cordova, reason: collision with root package name */
    private CordovaInterface f11cordova;
    private String roomId;
    private String token;

    @Override // org.apache.cordova.CordovaPlugin
    public void initialize(CordovaInterface cordovaInterface, CordovaWebView cordovaWebView) {
        super.initialize(cordovaInterface, cordovaWebView);
        this.f11cordova = cordovaInterface;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // org.apache.cordova.CordovaPlugin
    public boolean execute(String str, JSONArray jSONArray, CallbackContext callbackContext) {
        this.callbackContext = callbackContext;
        str.hashCode();
        switch (str) {
            case "hasRequiredPermissions":
                hasRequiredPermissions(callbackContext);
                return true;
            case "openRoom":
                registerCallListener(callbackContext);
                openRoom(jSONArray);
                return true;
            case "closeRoom":
                closeRoom(callbackContext);
                return true;
            case "requestPermissions":
                requestRequiredPermissions();
                return true;
            default:
                return true;
        }
    }

    public void openRoom(JSONArray jSONArray) {
        try {
            this.token = jSONArray.getString(0);
            final String string = jSONArray.getString(1);
            this.roomId = string;
            final String str = this.token;
            if (jSONArray.length() > 2) {
                this.config.parse(jSONArray.optJSONObject(2));
            }
            LOG.d(TAG, "TOKEN: " + str);
            LOG.d(TAG, "ROOMID: " + string);
            this.f11cordova.getThreadPool().execute(new Runnable() { // from class: org.apache.cordova.twiliovideo.TwilioVideo.1
                @Override // java.lang.Runnable
                public void run() {
                    Intent intent = new Intent("android.intent.action.VIEW");
                    intent.setClass(this.f5cordova.getActivity().getBaseContext(), TwilioVideoActivity.class);
                    intent.setPackage(this.f5cordova.getActivity().getApplicationContext().getPackageName());
                    intent.putExtra("token", str);
                    intent.putExtra("roomId", string);
                    intent.putExtra("config", TwilioVideo.this.config);
                    this.f5cordova.getActivity().startActivity(intent);
                }
            });
        } catch (JSONException e) {
            Log.e(TAG, "Couldn't open room. No valid input params", e);
        }
    }

    private void registerCallListener(final CallbackContext callbackContext) {
        if (callbackContext == null) {
            return;
        }
        TwilioVideoManager.getInstance().setEventObserver(new CallEventObserver() { // from class: org.apache.cordova.twiliovideo.TwilioVideo.2
            @Override // org.apache.cordova.twiliovideo.CallEventObserver
            public void onEvent(String str, JSONObject jSONObject) {
                Log.i(TwilioVideo.TAG, String.format("Event received: %s with data: %s", str, jSONObject));
                JSONObject jSONObject2 = new JSONObject();
                try {
                    jSONObject2.putOpt(NotificationCompat.CATEGORY_EVENT, str);
                    jSONObject2.putOpt("data", jSONObject);
                    PluginResult pluginResult = new PluginResult(PluginResult.Status.OK, jSONObject2);
                    pluginResult.setKeepCallback(true);
                    callbackContext.sendPluginResult(pluginResult);
                } catch (JSONException unused) {
                    Log.e(TwilioVideo.TAG, "Failed to create event: " + str);
                }
            }
        });
    }

    private void closeRoom(CallbackContext callbackContext) {
        if (TwilioVideoManager.getInstance().publishDisconnection()) {
            callbackContext.success();
        } else {
            callbackContext.error("Twilio video is not running");
        }
    }

    private void hasRequiredPermissions(CallbackContext callbackContext) {
        boolean zHasPermission = true;
        for (String str : PERMISSIONS_REQUIRED) {
            zHasPermission = this.f11cordova.hasPermission(str);
            if (!zHasPermission) {
                break;
            }
        }
        callbackContext.sendPluginResult(new PluginResult(PluginResult.Status.OK, zHasPermission));
    }

    private void requestRequiredPermissions() {
        this.f11cordova.requestPermissions(this, 1, PERMISSIONS_REQUIRED);
    }

    @Override // org.apache.cordova.CordovaPlugin
    public void onRequestPermissionResult(int i, String[] strArr, int[] iArr) {
        if (i == 1) {
            boolean z = true;
            for (int i2 : iArr) {
                z &= i2 == 0;
            }
            this.callbackContext.sendPluginResult(new PluginResult(PluginResult.Status.OK, z));
            return;
        }
        this.callbackContext.sendPluginResult(new PluginResult(PluginResult.Status.OK, false));
    }

    @Override // org.apache.cordova.CordovaPlugin
    public Bundle onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putString("token", this.token);
        bundle.putString("roomId", this.roomId);
        bundle.putSerializable("config", this.config);
        return bundle;
    }

    @Override // org.apache.cordova.CordovaPlugin
    public void onRestoreStateForActivityResult(Bundle bundle, CallbackContext callbackContext) {
        this.token = bundle.getString("token");
        this.roomId = bundle.getString("roomId");
        this.config = (CallConfig) bundle.getSerializable("config");
        this.callbackContext = callbackContext;
    }
}
