package com.twilio.video;

import java.nio.ByteBuffer;

/* JADX INFO: loaded from: classes.dex */
public interface AudioSink {
    void renderSample(ByteBuffer byteBuffer, int i, int i2, int i3);
}
