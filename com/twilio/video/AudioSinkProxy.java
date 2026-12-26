package com.twilio.video;

import android.os.Handler;
import android.os.HandlerThread;
import java.nio.ByteBuffer;

/* JADX INFO: loaded from: classes.dex */
class AudioSinkProxy implements AudioSink {
    private final AudioSink audioSink;
    private final Handler handler;
    private final HandlerThread handlerThread;
    private boolean isReleased = false;

    AudioSinkProxy(AudioSink audioSink) {
        this.audioSink = audioSink;
        HandlerThread handlerThread = new HandlerThread(audioSink.toString());
        this.handlerThread = handlerThread;
        handlerThread.start();
        this.handler = new Handler(handlerThread.getLooper());
    }

    @Override // com.twilio.video.AudioSink
    public void renderSample(final ByteBuffer byteBuffer, final int i, final int i2, final int i3) {
        if (this.isReleased) {
            return;
        }
        this.handler.post(new Runnable() { // from class: com.twilio.video.AudioSinkProxy$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m98lambda$renderSample$0$comtwiliovideoAudioSinkProxy(byteBuffer, i, i2, i3);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$renderSample$0$com-twilio-video-AudioSinkProxy, reason: not valid java name */
    /* synthetic */ void m98lambda$renderSample$0$comtwiliovideoAudioSinkProxy(ByteBuffer byteBuffer, int i, int i2, int i3) {
        this.audioSink.renderSample(byteBuffer, i, i2, i3);
    }

    public void release() {
        this.isReleased = true;
        this.handlerThread.quit();
    }
}
