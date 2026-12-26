package me.pushy.sdk.cordova.internal;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import me.pushy.sdk.Pushy;
import me.pushy.sdk.config.PushyLogging;
import me.pushy.sdk.cordova.internal.config.PushyIntentExtras;
import me.pushy.sdk.cordova.internal.util.PushyPersistence;
import me.pushy.sdk.util.PushyStringUtils;
import me.pushy.sdk.util.exceptions.PushyException;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaInterface;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CordovaWebView;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PushyPlugin extends CordovaPlugin {
    private static PushyPlugin mInstance;
    private CallbackContext mNotificationClickHandler;
    private CallbackContext mNotificationHandler;

    @Override // org.apache.cordova.CordovaPlugin
    public void initialize(CordovaInterface cordovaInterface, CordovaWebView cordovaWebView) {
        super.initialize(cordovaInterface, cordovaWebView);
        mInstance = this;
    }

    @Override // org.apache.cordova.CordovaPlugin
    public boolean execute(final String str, final JSONArray jSONArray, final CallbackContext callbackContext) throws JSONException {
        this.f5cordova.getThreadPool().execute(new Runnable() { // from class: me.pushy.sdk.cordova.internal.PushyPlugin.1
            @Override // java.lang.Runnable
            public void run() {
                if (str.equals("listen")) {
                    Pushy.listen(PushyPlugin.this.f5cordova.getActivity());
                }
                if (str.equals("register")) {
                    PushyPlugin.this.register(callbackContext);
                }
                if (str.equals("setNotificationListener")) {
                    PushyPlugin.this.setNotificationListener(callbackContext);
                }
                if (str.equals("setNotificationClickListener")) {
                    PushyPlugin.this.setNotificationClickListener(callbackContext);
                }
                if (str.equals("isRegistered")) {
                    PushyPlugin.this.isRegistered(callbackContext);
                }
                if (str.equals("unregister")) {
                    Pushy.unregister(PushyPlugin.this.f5cordova.getActivity());
                }
                if (str.equals("subscribe")) {
                    PushyPlugin.this.subscribe(jSONArray, callbackContext);
                }
                if (str.equals("unsubscribe")) {
                    PushyPlugin.this.unsubscribe(jSONArray, callbackContext);
                }
                if (str.equals("setAppId")) {
                    PushyPlugin.this.setAppId(jSONArray, callbackContext);
                }
                if (str.equals("setProxyEndpoint")) {
                    PushyPlugin.this.setProxyEndpoint(jSONArray, callbackContext);
                }
                if (str.equals("setEnterpriseConfig")) {
                    PushyPlugin.this.setEnterpriseConfig(jSONArray, callbackContext);
                }
                if (str.equals("setEnterpriseCertificate")) {
                    PushyPlugin.this.setEnterpriseCertificate(jSONArray, callbackContext);
                }
                if (str.equals("setNotificationIcon")) {
                    PushyPlugin.this.setNotificationIcon(jSONArray);
                }
                if (str.equals("toggleFCM")) {
                    PushyPlugin.this.toggleFCM(jSONArray, callbackContext);
                }
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setNotificationListener(CallbackContext callbackContext) {
        this.mNotificationHandler = callbackContext;
        deliverPendingNotifications();
    }

    @Override // org.apache.cordova.CordovaPlugin
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        onNotificationClicked(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setNotificationClickListener(CallbackContext callbackContext) {
        this.mNotificationClickHandler = callbackContext;
        if (this.f5cordova.getActivity().getIntent().getBooleanExtra(PushyIntentExtras.NOTIFICATION_CLICKED, false)) {
            onNotificationClicked(this.f5cordova.getActivity().getIntent());
        }
    }

    private void deliverPendingNotifications() {
        if (isActivityRunning()) {
            JSONArray pendingNotifications = PushyPersistence.getPendingNotifications(this.f5cordova.getActivity());
            if (pendingNotifications.length() > 0) {
                for (int i = 0; i < pendingNotifications.length(); i++) {
                    try {
                        onNotificationReceived(pendingNotifications.getJSONObject(i), this.f5cordova.getActivity());
                    } catch (JSONException e) {
                        Log.e(PushyLogging.TAG, "Failed to parse JSON object:" + e.getMessage(), e);
                    }
                }
                PushyPersistence.clearPendingNotifications(this.f5cordova.getActivity());
            }
        }
    }

    private boolean isActivityRunning() {
        Activity activity = this.f5cordova.getActivity();
        return (activity == null || activity.isFinishing()) ? false : true;
    }

    public static void onNotificationReceived(JSONObject jSONObject, Context context) {
        PushyPlugin pushyPlugin = mInstance;
        if (pushyPlugin == null || !pushyPlugin.isActivityRunning() || mInstance.mNotificationHandler == null) {
            PushyPersistence.persistNotification(jSONObject, context);
            return;
        }
        PluginResult pluginResult = new PluginResult(PluginResult.Status.OK, jSONObject);
        pluginResult.setKeepCallback(true);
        mInstance.mNotificationHandler.sendPluginResult(pluginResult);
    }

    public static void onNotificationClicked(Intent intent) {
        PushyPlugin pushyPlugin = mInstance;
        if (pushyPlugin == null || !pushyPlugin.isActivityRunning() || mInstance.mNotificationClickHandler == null || !intent.getBooleanExtra(PushyIntentExtras.NOTIFICATION_CLICKED, false)) {
            return;
        }
        String stringExtra = intent.getStringExtra(PushyIntentExtras.NOTIFICATION_PAYLOAD);
        if (PushyStringUtils.stringIsNullOrEmpty(stringExtra)) {
            return;
        }
        try {
            PluginResult pluginResult = new PluginResult(PluginResult.Status.OK, new JSONObject(stringExtra));
            pluginResult.setKeepCallback(true);
            mInstance.mNotificationClickHandler.sendPluginResult(pluginResult);
        } catch (Exception e) {
            Log.e(PushyLogging.TAG, "Failed to parse notification click data into JSONObject:" + e.getMessage(), e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void register(CallbackContext callbackContext) {
        try {
            callbackContext.success(Pushy.register(this.f5cordova.getActivity()));
        } catch (PushyException e) {
            callbackContext.error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void isRegistered(CallbackContext callbackContext) {
        callbackContext.sendPluginResult(new PluginResult(PluginResult.Status.OK, Pushy.isRegistered(this.f5cordova.getActivity())));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAppId(JSONArray jSONArray, CallbackContext callbackContext) {
        String str = null;
        if (jSONArray.length() == 0) {
            Pushy.setAppId(null, this.f5cordova.getActivity());
            callbackContext.success();
            return;
        }
        try {
            String string = jSONArray.getString(0);
            if (!string.equals("null")) {
                str = string;
            }
            Pushy.setAppId(str, this.f5cordova.getActivity());
            callbackContext.success();
        } catch (Exception e) {
            callbackContext.error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setEnterpriseConfig(JSONArray jSONArray, CallbackContext callbackContext) {
        String string;
        String string2;
        try {
            if (jSONArray.length() <= 0 || jSONArray.getString(0).equals("null") || jSONArray.getString(0).trim().equals("")) {
                string = null;
                string2 = null;
            } else {
                string = jSONArray.getString(0);
                string2 = jSONArray.getString(1);
            }
            Pushy.setEnterpriseConfig(string, string2, this.f5cordova.getActivity());
            callbackContext.success();
        } catch (Exception e) {
            callbackContext.error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setProxyEndpoint(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Pushy.setProxyEndpoint((jSONArray.length() <= 0 || jSONArray.getString(0).equals("null") || jSONArray.getString(0).trim().equals("")) ? null : jSONArray.getString(0), this.f5cordova.getActivity());
            callbackContext.success();
        } catch (Exception e) {
            callbackContext.error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleFCM(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Pushy.toggleFCM(jSONArray.getBoolean(0), this.f5cordova.getActivity());
            callbackContext.success();
        } catch (Exception e) {
            callbackContext.error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setEnterpriseCertificate(JSONArray jSONArray, CallbackContext callbackContext) {
        String str = null;
        try {
            String string = jSONArray.getString(0);
            try {
                if (!string.equals("null")) {
                    str = string;
                }
            } catch (JSONException unused) {
            }
        } catch (JSONException unused2) {
        }
        Pushy.setEnterpriseCertificate(str, this.f5cordova.getActivity());
        callbackContext.success();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setNotificationIcon(JSONArray jSONArray) {
        try {
            PushyPersistence.setNotificationIcon(jSONArray.getString(0), this.f5cordova.getActivity());
        } catch (JSONException unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void subscribe(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Pushy.subscribe(jSONArray.getString(0), this.f5cordova.getActivity());
            callbackContext.success();
        } catch (Exception e) {
            callbackContext.error(e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unsubscribe(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Pushy.unsubscribe(jSONArray.getString(0), this.f5cordova.getActivity());
            callbackContext.success();
        } catch (Exception e) {
            callbackContext.error(e.getMessage());
        }
    }
}
