package me.pushy.sdk.util;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.PersistableBundle;
import me.pushy.sdk.config.PushyMQTT;
import me.pushy.sdk.config.PushyPreferenceKeys;
import me.pushy.sdk.services.PushyJobService;
import me.pushy.sdk.services.PushySocketService;
import me.pushy.sdk.util.exceptions.PushyException;

/* JADX INFO: loaded from: classes2.dex */
public class PushyServiceManager {
    public static void start(final Context context) {
        if (PushyAuthentication.getDeviceCredentials(context) == null) {
            return;
        }
        if (!PushyPreferences.getBoolean(PushyPreferenceKeys.NOTIFICATIONS_ENABLED, true, context)) {
            PushyLogger.d("Notifications have been disabled by the app");
            return;
        }
        if (usingJobService()) {
            PushyJobService.main(context);
        } else {
            startSocketServiceWithAction(context, PushySocketService.ACTION_START);
        }
        if (PushyPreferences.getBoolean(PushyPreferenceKeys.ANDROID_ID_PERSISTED, false, context) || PushyPersistence.getAndroidId(context) == null) {
            return;
        }
        AsyncTask.execute(new Runnable() { // from class: me.pushy.sdk.util.PushyServiceManager.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (PushyAuthentication.validateCredentials(PushyAuthentication.getDeviceCredentials(context), context)) {
                        PushyPreferences.saveBoolean(PushyPreferenceKeys.ANDROID_ID_PERSISTED, true, context);
                        PushyLogger.d("Android ID persisted successfully");
                    }
                } catch (PushyException e) {
                    PushyLogger.e("Failed to persist Android ID in background thread, will retry later", e);
                }
            }
        });
    }

    public static boolean usingJobService() {
        return Build.VERSION.SDK_INT >= 23 && !PushySocketService.isForegroundServiceEnabled();
    }

    public static void stop(Context context) {
        if (usingJobService()) {
            executeJobCommand("stop", context);
        } else {
            context.stopService(new Intent(context, (Class<?>) PushySocketService.class));
        }
    }

    private static void startSocketServiceWithAction(Context context, String str) {
        Intent intent = new Intent(context, (Class<?>) PushySocketService.class);
        intent.setAction(str);
        if (PushySocketService.isForegroundServiceEnabled() && Build.VERSION.SDK_INT >= 26) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    private static void executeJobCommand(String str, Context context) {
        ComponentName componentName = new ComponentName(context.getPackageName(), PushyJobService.class.getName());
        PersistableBundle persistableBundle = new PersistableBundle();
        persistableBundle.putString("command", str);
        try {
            ((JobScheduler) context.getSystemService("jobscheduler")).schedule(new JobInfo.Builder(PushyMQTT.MQTT_JOB_ID, componentName).setExtras(persistableBundle).setRequiredNetworkType(1).setMinimumLatency(1L).setOverrideDeadline(1L).setPersisted(true).build());
        } catch (IllegalArgumentException unused) {
            PushyLogger.e("Pushy SDK 1.0.35 and up requires 'PushyJobService' to be defined in the AndroidManifest.xml: https://bit.ly/2O3fHEX");
            if (context instanceof Activity) {
                try {
                    new AlertDialog.Builder(context).setTitle("Error").setMessage("Pushy SDK 1.0.35 and up requires 'PushyJobService' to be defined in the AndroidManifest.xml: https://bit.ly/2O3fHEX").create().show();
                } catch (Exception unused2) {
                }
            }
        }
    }
}
