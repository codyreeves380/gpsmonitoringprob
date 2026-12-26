package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
class JniUtils {
    private static native String nativeJavaUtf16StringToStdString(String str);

    JniUtils() {
    }

    static String javaUtf16StringToStdString(String str) {
        return nativeJavaUtf16StringToStdString(str);
    }
}
