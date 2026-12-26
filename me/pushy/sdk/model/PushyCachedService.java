package me.pushy.sdk.model;

import android.util.Log;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import java.lang.reflect.Method;
import me.pushy.sdk.config.PushyLogging;

/* JADX INFO: loaded from: classes2.dex */
public class PushyCachedService {
    Method mOnMessageReceivedMethod;
    Method mOnNewTokenMethod;
    FirebaseMessagingService mService;

    public PushyCachedService(FirebaseMessagingService firebaseMessagingService, Method method, Method method2) {
        this.mService = firebaseMessagingService;
        this.mOnNewTokenMethod = method;
        this.mOnMessageReceivedMethod = method2;
    }

    public void onMessageReceived(RemoteMessage remoteMessage) {
        if (this.mOnMessageReceivedMethod == null) {
            return;
        }
        Log.d(PushyLogging.TAG, "Invoking cached 3rd-party FCM service " + this.mService.getClass().getName() + ".onMessageReceived(RemoteMessage) via reflection");
        try {
            this.mOnMessageReceivedMethod.invoke(this.mService, remoteMessage);
        } catch (Exception e) {
            Log.e(PushyLogging.TAG, "Invoking cached 3rd-party FCM service " + this.mService.getClass().getName() + ".onMessageReceived(RemoteMessage) via reflection failed", e);
        }
    }

    public void onNewToken(String str) {
        if (this.mOnNewTokenMethod == null) {
            return;
        }
        Log.d(PushyLogging.TAG, "Invoking cached 3rd-party FCM service " + this.mService.getClass().getName() + ".onNewToken(String) via reflection");
        try {
            this.mOnNewTokenMethod.invoke(this.mService, str);
        } catch (Exception e) {
            Log.e(PushyLogging.TAG, "Invoking cached 3rd-party FCM service " + this.mService.getClass().getName() + ".onNewToken(String) via reflection failed", e);
        }
    }
}
