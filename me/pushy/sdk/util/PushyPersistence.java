package me.pushy.sdk.util;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import me.pushy.sdk.config.PushyPreferenceKeys;
import me.pushy.sdk.config.PushyStorage;
import me.pushy.sdk.lib.paho.MqttTopic;

/* JADX INFO: loaded from: classes2.dex */
public class PushyPersistence {
    public static String getAndroidId(Context context) {
        String string = Settings.Secure.getString(context.getContentResolver(), "android_id");
        if (string == null) {
            return string;
        }
        return (string + "-" + Build.MANUFACTURER + "-" + Build.MODEL).replaceAll(" ", "-");
    }

    public static String getEnvironmentPreferenceKey(String str, Context context) {
        if (!PushyEnterprise.isConfigured(context)) {
            return str;
        }
        return str + PushyPreferenceKeys.ENTERPRISE_KEY_SUFFIX;
    }

    public static String getEnvironmentExternalStoragePath(String str, Context context) {
        if (PushyEnterprise.isConfigured(context)) {
            str = PushyStorage.EXTERNAL_STORAGE_FILE_ENTERPRISE_PREFIX + str;
        }
        return PushyStorage.EXTERNAL_STORAGE_DIRECTORY + context.getPackageName() + MqttTopic.TOPIC_LEVEL_SEPARATOR + str;
    }
}
