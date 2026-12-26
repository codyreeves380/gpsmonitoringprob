package me.pushy.sdk.model;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.lang.reflect.Method;
import me.pushy.sdk.config.PushyLogging;

/* JADX INFO: loaded from: classes2.dex */
public class PushyCachedBroadcastReceiver {
    BroadcastReceiver mBroadcastReceiver;
    Method mOnReceiveMethod;

    public PushyCachedBroadcastReceiver(BroadcastReceiver broadcastReceiver, Method method) {
        this.mOnReceiveMethod = method;
        this.mBroadcastReceiver = broadcastReceiver;
    }

    public void execute(Context context, Intent intent) {
        try {
            this.mOnReceiveMethod.invoke(this.mBroadcastReceiver, context, intent);
        } catch (Exception e) {
            Log.e(PushyLogging.TAG, "Invoking push receiver via reflection failed", e);
        }
    }

    public BroadcastReceiver getReceiver() {
        return this.mBroadcastReceiver;
    }
}
