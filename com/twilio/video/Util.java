package com.twilio.video;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

/* JADX INFO: loaded from: classes.dex */
final class Util {
    Util() {
    }

    static Handler createCallbackHandler() {
        Handler handler;
        Looper looperMyLooper = Looper.myLooper();
        if (looperMyLooper != null) {
            handler = new Handler(looperMyLooper);
        } else {
            Looper mainLooper = Looper.getMainLooper();
            handler = mainLooper != null ? new Handler(mainLooper) : null;
        }
        if (handler != null) {
            return handler;
        }
        throw new IllegalThreadStateException("This thread must be able to obtain a Looper");
    }

    static boolean permissionGranted(Context context, String str) {
        return context.checkCallingOrSelfPermission(str) == 0;
    }
}
