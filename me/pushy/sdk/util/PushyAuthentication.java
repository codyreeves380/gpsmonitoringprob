package me.pushy.sdk.util;

import android.content.Context;
import java.io.IOException;
import me.pushy.sdk.config.PushyPreferenceKeys;
import me.pushy.sdk.config.PushyStorage;
import me.pushy.sdk.lib.jackson.core.JsonProcessingException;
import me.pushy.sdk.model.PushyDeviceCredentials;
import me.pushy.sdk.model.api.PushyAuthRequest;
import me.pushy.sdk.model.api.PushyAuthResponse;
import me.pushy.sdk.util.exceptions.PushyException;
import me.pushy.sdk.util.exceptions.PushyJsonParseException;

/* JADX INFO: loaded from: classes2.dex */
public class PushyAuthentication {
    public static PushyDeviceCredentials getDeviceCredentials(Context context) {
        PushyDeviceCredentials pushyDeviceCredentials = new PushyDeviceCredentials();
        pushyDeviceCredentials.token = PushyPreferences.getString(PushyPersistence.getEnvironmentPreferenceKey(PushyPreferenceKeys.DEVICE_TOKEN, context), null, context);
        pushyDeviceCredentials.authKey = PushyPreferences.getString(PushyPersistence.getEnvironmentPreferenceKey(PushyPreferenceKeys.DEVICE_AUTH_KEY, context), null, context);
        String environmentExternalStoragePath = PushyPersistence.getEnvironmentExternalStoragePath(PushyStorage.EXTERNAL_STORAGE_TOKEN_FILE, context);
        String environmentExternalStoragePath2 = PushyPersistence.getEnvironmentExternalStoragePath(PushyStorage.EXTERNAL_STORAGE_AUTH_KEY_FILE, context);
        if (pushyDeviceCredentials.token == null || pushyDeviceCredentials.authKey == null) {
            try {
                if (PushyIO.fileExists(environmentExternalStoragePath)) {
                    pushyDeviceCredentials.token = PushyIO.readFromFile(environmentExternalStoragePath, context);
                }
                if (PushyIO.fileExists(environmentExternalStoragePath2)) {
                    pushyDeviceCredentials.authKey = PushyIO.readFromFile(environmentExternalStoragePath2, context);
                }
                if (!PushyStringUtils.stringIsNullOrEmpty(pushyDeviceCredentials.token) && !PushyStringUtils.stringIsNullOrEmpty(pushyDeviceCredentials.authKey)) {
                    saveDeviceCredentials(pushyDeviceCredentials, context);
                    if (PushyPreferences.getBoolean(PushyPreferenceKeys.FCM_ENABLED, false, context)) {
                        PushyFirebase.register(context);
                    }
                }
            } catch (Exception unused) {
            }
        }
        if (pushyDeviceCredentials.token == null || pushyDeviceCredentials.authKey == null) {
            return null;
        }
        return pushyDeviceCredentials;
    }

    public static void clearDeviceCredentials(Context context) {
        PushyPreferences.remove(PushyPersistence.getEnvironmentPreferenceKey(PushyPreferenceKeys.DEVICE_TOKEN, context), context);
        PushyPreferences.remove(PushyPersistence.getEnvironmentPreferenceKey(PushyPreferenceKeys.DEVICE_AUTH_KEY, context), context);
    }

    public static void saveDeviceCredentials(PushyDeviceCredentials pushyDeviceCredentials, Context context) {
        PushyPreferences.saveString(PushyPersistence.getEnvironmentPreferenceKey(PushyPreferenceKeys.DEVICE_TOKEN, context), pushyDeviceCredentials.token, context);
        PushyPreferences.saveString(PushyPersistence.getEnvironmentPreferenceKey(PushyPreferenceKeys.DEVICE_AUTH_KEY, context), pushyDeviceCredentials.authKey, context);
    }

    public static boolean validateCredentials(PushyDeviceCredentials pushyDeviceCredentials, Context context) throws PushyException {
        if (pushyDeviceCredentials == null) {
            return false;
        }
        try {
            try {
                PushyAuthResponse pushyAuthResponse = (PushyAuthResponse) PushySingleton.getJackson().readValue(PushyHTTP.post(PushyEndpoints.getAPIEndpoint(context) + "/devices/auth", PushySingleton.getJackson().writeValueAsString(new PushyAuthRequest(pushyDeviceCredentials, PushyPreferences.getString(PushyPreferenceKeys.APP_ID, null, context), PushyPersistence.getAndroidId(context))), context), PushyAuthResponse.class);
                if (PushyStringUtils.stringIsNullOrEmpty(pushyAuthResponse.error)) {
                    return pushyAuthResponse.success;
                }
                PushyLogger.e("Device auth validation failed: " + pushyAuthResponse.error);
                return false;
            } catch (IOException e) {
                throw new PushyJsonParseException(e.getMessage());
            }
        } catch (JsonProcessingException e2) {
            throw new PushyJsonParseException(e2.getMessage());
        }
    }
}
