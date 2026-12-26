package me.pushy.sdk.util;

import android.content.Context;
import me.pushy.sdk.config.PushyPermissions;
import me.pushy.sdk.config.PushyPreferenceKeys;

/* JADX INFO: loaded from: classes2.dex */
public class PushyPermissionVerification {
    public static void verifyManifestPermissions(Context context) {
        if (!PushyPreferences.getBoolean(PushyPreferenceKeys.PERMISSION_ENFORCEMENT, true, context)) {
            PushyLogger.d("Warning: AndroidManifest permission verification disabled by developer (call Pushy.togglePermissionVerification(true) to enable)");
            return;
        }
        for (String str : PushyPermissions.REQUIRED_MANIFEST_PERMISSIONS) {
            if (context.checkCallingOrSelfPermission(str) != 0) {
                PushyLogger.e("The Pushy Android SDK requires the \"" + str + "\" permission to be defined in your AndroidManifest.xml.\nFor an updated list of required permissions, please visit https://bit.ly/3GfZoys. You may call Pushy.togglePermissionVerification(false) to disable this message.");
            }
        }
    }
}
