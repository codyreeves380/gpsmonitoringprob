package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
public enum VideoPixelFormat {
    NV21,
    RGBA_8888;

    private int value = Integer.MIN_VALUE;

    private native int nativeGetValue(String str);

    VideoPixelFormat() {
    }

    int getValue() {
        if (isUnset()) {
            this.value = nativeGetValue(name());
        }
        return this.value;
    }

    boolean isUnset() {
        return this.value == Integer.MIN_VALUE;
    }
}
