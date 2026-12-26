package me.pushy.sdk.cordova.internal.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import me.pushy.sdk.cordova.internal.PushyPlugin;
import me.pushy.sdk.cordova.internal.util.PushyPersistence;

/* JADX INFO: loaded from: classes.dex */
public class PushyPushReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        PushyPlugin.onNotificationReceived(PushyPersistence.getJSONObjectFromIntentExtras(intent), context);
    }
}
