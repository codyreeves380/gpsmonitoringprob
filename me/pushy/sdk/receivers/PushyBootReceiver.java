package me.pushy.sdk.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import me.pushy.sdk.util.PushyLogger;
import me.pushy.sdk.util.PushyServiceManager;

/* JADX INFO: loaded from: classes2.dex */
public class PushyBootReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        PushyLogger.d("Device boot complete");
        PushyServiceManager.start(context);
    }
}
