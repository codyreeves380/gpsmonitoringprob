package me.pushy.sdk;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import capacitor.cordova.android.plugins.R;
import java.util.List;
import java.util.Random;
import me.pushy.sdk.config.PushyLogging;
import me.pushy.sdk.cordova.internal.config.PushyIntentExtras;
import me.pushy.sdk.cordova.internal.util.PushyPersistence;
import me.pushy.sdk.lib.paho.MqttTopic;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PushReceiver extends BroadcastReceiver {
    public static final String AIR_MAIL_TYPE_ID = "ddb3d0ba-9855-11e9-a0a4-005056bb0b12";
    public static final String CALENDAR_ITEM_ALARM_TYPE_ID = "59933f45-47f0-4e31-8eb5-22fff6d88a08";
    public static final String CHECKIN_REQUEST_TYPE_ID = "59933f47-39b0-44a5-b26c-230ef6d88a08";
    public static final String PARTICIPANT_VERIFICATION_PHOTO_REQUEST_TYPE = "0a6ae970-50b3-4bec-8a91-95b88cce1344";
    public static final String VIDEO_CONFERENCE_TYPE_ID = "5f3540df-7bd4-41a5-9f5c-7fa8f6d88a08";

    private static String getAppName(Context context) {
        return context.getPackageManager().getApplicationLabel(context.getApplicationInfo()).toString();
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String string;
        long j;
        Integer numValueOf;
        JSONObject jSONObjectFromIntentExtras = PushyPersistence.getJSONObjectFromIntentExtras(intent);
        try {
            string = jSONObjectFromIntentExtras.getString("background");
        } catch (JSONException e) {
            Log.e(PushyLogging.TAG, "Failed to retrieve notification payload 'background' as JSONObject:" + e.getMessage(), e);
            string = "0";
        }
        Log.i(PushyLogging.TAG, "Received push notification:\n" + jSONObjectFromIntentExtras.toString());
        if (!string.equals("1") && !isInForeground(context)) {
            String appName = getAppName(context);
            if (intent.getStringExtra("title") != null) {
                appName = intent.getStringExtra("title");
            }
            String stringExtra = intent.getStringExtra("body") != null ? intent.getStringExtra("body") : "";
            try {
                numValueOf = Integer.valueOf(Integer.parseInt(jSONObjectFromIntentExtras.getString("notificationId")));
            } catch (JSONException e2) {
                Integer numValueOf2 = Integer.valueOf(Integer.valueOf(new Random().nextInt(999999998)).intValue() + 1);
                Log.e(PushyLogging.TAG, "Failed to retrieve notification payload 'notificationId' as JSONObject:" + e2.getMessage(), e2);
                numValueOf = numValueOf2;
            }
            try {
                String string2 = jSONObjectFromIntentExtras.getString("pushNotificationTypeId");
                Notification.Builder contentIntent = new Notification.Builder(context).setAutoCancel(true).setContentTitle(appName).setContentText(stringExtra).setVibrate(new long[]{0, 400, 250, 400}).setSmallIcon(R.drawable.ic_notification).setSound(RingtoneManager.getDefaultUri(2)).setContentIntent(getMainActivityPendingIntent(context, intent, numValueOf));
                NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
                setNotificationChannel(string2, contentIntent, context);
                notificationManager.notify(numValueOf.intValue(), contentIntent.build());
                return;
            } catch (Exception e3) {
                Log.e(PushyLogging.TAG, e3.getMessage(), e3);
                return;
            }
        }
        try {
            if (PARTICIPANT_VERIFICATION_PHOTO_REQUEST_TYPE.equals(jSONObjectFromIntentExtras.getString("pushNotificationTypeId"))) {
                if (!jSONObjectFromIntentExtras.isNull("cancelled")) {
                    try {
                        Log.d(PushyLogging.TAG, "cancel");
                        String string3 = jSONObjectFromIntentExtras.getString("participantVerificationPhotoId");
                        Intent intent2 = new Intent("com.corrisoft.CANCEL_VERIFICATION_PHOTO_REQUEST");
                        intent2.setPackage(context.getPackageName());
                        intent2.putExtra("pvpId", string3);
                        context.sendBroadcast(intent2);
                        return;
                    } catch (Exception unused) {
                        Log.e(PushyLogging.TAG, "There was something wrong with the pvp cancel payload");
                        return;
                    }
                }
                try {
                    Log.d(PushyLogging.TAG, "Verification photo request detected");
                    JSONObject jSONObject = new JSONObject(jSONObjectFromIntentExtras.getString("participantVerificationPhotoRequest"));
                    Intent intent3 = new Intent("com.corrisoft.VERIFICATION_PHOTO_REQUEST");
                    intent3.setPackage(context.getPackageName());
                    intent3.putExtra("pvpId", jSONObject.getString("participantVerificationPhotoId"));
                    intent3.putExtra("pvpTypeId", jSONObject.getString("participantVerificationPhotoTypeId"));
                    intent3.putExtra("pvpCreated", jSONObject.getLong("created"));
                    try {
                        j = Long.parseLong(jSONObjectFromIntentExtras.getString("pvpTimer"));
                    } catch (Exception unused2) {
                        Log.e(PushyLogging.TAG, "Failed to get pvpTimeoutSeconds");
                        j = 90;
                    }
                    intent3.putExtra("pvpTimeoutSeconds", j);
                    context.sendBroadcast(intent3);
                    return;
                } catch (Exception unused3) {
                    Log.e(PushyLogging.TAG, "There was something wrong with the pvp payload");
                    return;
                }
                Log.e(PushyLogging.TAG, "Error checking push notification type:" + e.getMessage(), e);
            }
        } catch (JSONException e4) {
            Log.e(PushyLogging.TAG, "Error checking push notification type:" + e4.getMessage(), e4);
        }
    }

    private int getNotificationIcon(Context context) {
        String notificationIcon = PushyPersistence.getNotificationIcon(context);
        if (notificationIcon == null) {
            return android.R.drawable.ic_dialog_info;
        }
        Resources resources = context.getResources();
        String packageName = context.getPackageName();
        int identifier = resources.getIdentifier(notificationIcon, "drawable", packageName);
        if (identifier != 0) {
            return identifier;
        }
        int identifier2 = resources.getIdentifier(notificationIcon, "mipmap", packageName);
        return identifier2 != 0 ? identifier2 : android.R.drawable.ic_dialog_info;
    }

    private PendingIntent getMainActivityPendingIntent(Context context, Intent intent, Integer num) {
        PushyPersistence.getJSONObjectFromIntentExtras(intent).toString();
        Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(context.getApplicationContext().getPackageName());
        launchIntentForPackage.addFlags(603979776);
        launchIntentForPackage.putExtra(PushyIntentExtras.NOTIFICATION_CLICKED, true);
        launchIntentForPackage.putExtra(PushyIntentExtras.NOTIFICATION_PAYLOAD, PushyPersistence.getJSONObjectFromIntentExtras(intent).toString());
        return PendingIntent.getActivity(context, Integer.valueOf(num.intValue() + 1).intValue(), launchIntentForPackage, 67108864);
    }

    private boolean isInForeground(Context context) {
        List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = ((ActivityManager) context.getSystemService("activity")).getRunningAppProcesses();
        if (runningAppProcesses == null) {
            return false;
        }
        String packageName = context.getApplicationContext().getPackageName();
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : runningAppProcesses) {
            if (runningAppProcessInfo.importance == 100 && runningAppProcessInfo.processName.equals(packageName)) {
                return true;
            }
        }
        return false;
    }

    private void setNotificationChannel(String str, Notification.Builder builder, Context context) {
        Uri uri;
        String str2;
        String str3;
        str.hashCode();
        switch (str) {
            case "59933f47-39b0-44a5-b26c-230ef6d88a08":
                uri = Uri.parse("android.resource://" + context.getPackageName() + MqttTopic.TOPIC_LEVEL_SEPARATOR + R.raw.checkin_request);
                str2 = "Check-in Request";
                str3 = "checkin_request_channel";
                createNotificationChannel(context, "Check-in Request", "checkin_request_channel", uri);
                break;
            case "ddb3d0ba-9855-11e9-a0a4-005056bb0b12":
                uri = Uri.parse("android.resource://" + context.getPackageName() + MqttTopic.TOPIC_LEVEL_SEPARATOR + R.raw.air_mail);
                str2 = "AIR Mail";
                str3 = "air_mail_channel";
                createNotificationChannel(context, "AIR Mail", "air_mail_channel", uri);
                break;
            case "5f3540df-7bd4-41a5-9f5c-7fa8f6d88a08":
                uri = Uri.parse("android.resource://" + context.getPackageName() + MqttTopic.TOPIC_LEVEL_SEPARATOR + R.raw.video_conference);
                str2 = "Video Conference";
                str3 = "video_conference_channel";
                createNotificationChannel(context, "Video Conference", "video_conference_channel", uri);
                break;
            case "59933f45-47f0-4e31-8eb5-22fff6d88a08":
                uri = Uri.parse("android.resource://" + context.getPackageName() + MqttTopic.TOPIC_LEVEL_SEPARATOR + R.raw.calendar_alarm);
                str2 = "Calendar Reminder";
                str3 = "calendar_reminder_channel";
                createNotificationChannel(context, "Calendar Reminder", "calendar_reminder_channel", uri);
                break;
            default:
                Pushy.setNotificationChannel(builder, context);
                return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            builder.setChannelId(str3);
            createNotificationChannel(context, str2, str3, uri);
        } else {
            builder.setSound(uri, new AudioAttributes.Builder().setContentType(4).setUsage(5).build());
            builder.setVibrate(new long[]{0, 400, 250, 400});
        }
    }

    private void createNotificationChannel(Context context, String str, String str2, Uri uri) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
            NotificationChannel notificationChannel = new NotificationChannel(str2, str, 4);
            notificationChannel.setVibrationPattern(new long[]{0, 400, 250, 400});
            notificationChannel.enableLights(true);
            notificationChannel.enableVibration(true);
            notificationChannel.setSound(uri, new AudioAttributes.Builder().setContentType(4).setUsage(5).build());
            notificationManager.createNotificationChannel(notificationChannel);
            Log.d(PushyLogging.TAG, "Notification channel created: " + str2);
        }
    }
}
