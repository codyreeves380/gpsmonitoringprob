package com.twilio.video;

import android.content.Context;
import java.util.List;
import tvi.webrtc.SurfaceTextureHelper;

/* JADX INFO: loaded from: classes.dex */
final class VideoCapturerDelegate implements tvi.webrtc.VideoCapturer {
    private VideoCapturer.Listener listenerAdapter;
    private final VideoCapturer videoCapturer;
    private VideoPixelFormat videoPixelFormat;

    @Override // tvi.webrtc.VideoCapturer
    public void changeCaptureFormat(int i, int i2, int i3) {
    }

    @Override // tvi.webrtc.VideoCapturer
    public void dispose() {
    }

    VideoCapturerDelegate(VideoCapturer videoCapturer) {
        this.videoCapturer = videoCapturer;
    }

    public List<VideoFormat> getSupportedFormats() {
        return this.videoCapturer.getSupportedFormats();
    }

    @Override // tvi.webrtc.VideoCapturer
    public void initialize(SurfaceTextureHelper surfaceTextureHelper, Context context, tvi.webrtc.VideoCapturer.CapturerObserver capturerObserver) {
        this.listenerAdapter = new VideoCapturerListenerAdapter(capturerObserver);
        VideoCapturer videoCapturer = this.videoCapturer;
        if (videoCapturer instanceof CameraCapturer) {
            ((CameraCapturer) videoCapturer).setSurfaceTextureHelper(surfaceTextureHelper);
        } else if (videoCapturer instanceof ScreenCapturer) {
            ((ScreenCapturer) videoCapturer).setSurfaceTextureHelper(surfaceTextureHelper);
        } else if (videoCapturer instanceof Camera2Capturer) {
            ((Camera2Capturer) videoCapturer).setSurfaceTextureHelper(surfaceTextureHelper);
        }
    }

    @Override // tvi.webrtc.VideoCapturer
    public void startCapture(int i, int i2, int i3) {
        this.videoCapturer.startCapture(new VideoFormat(new VideoDimensions(i, i2), i3, this.videoPixelFormat), this.listenerAdapter);
    }

    @Override // tvi.webrtc.VideoCapturer
    public void stopCapture() throws InterruptedException {
        this.videoCapturer.stopCapture();
    }

    @Override // tvi.webrtc.VideoCapturer
    public boolean isScreencast() {
        return this.videoCapturer.isScreencast();
    }

    private void setVideoPixelFormat(VideoPixelFormat videoPixelFormat) {
        this.videoPixelFormat = videoPixelFormat;
    }

    static class NativeObserver implements tvi.webrtc.VideoCapturer.CapturerObserver {
        private final long nativeCapturer;

        private native void nativeCapturerStarted(long j, boolean z);

        private native void nativeOnByteBufferFrameCaptured(long j, byte[] bArr, int i, int i2, int i3, int i4, long j2);

        private native void nativeOnFrameCaptured(long j, int i, int i2, long j2, int i3, tvi.webrtc.VideoFrame.Buffer buffer);

        private native void nativeOnTextureFrameCaptured(long j, int i, int i2, int i3, float[] fArr, int i4, long j2);

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onCapturerStopped() {
        }

        public NativeObserver(long j) {
            this.nativeCapturer = j;
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onCapturerStarted(boolean z) {
            nativeCapturerStarted(this.nativeCapturer, z);
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onByteBufferFrameCaptured(byte[] bArr, int i, int i2, int i3, long j) {
            nativeOnByteBufferFrameCaptured(this.nativeCapturer, bArr, bArr.length, i, i2, i3, j);
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onTextureFrameCaptured(int i, int i2, int i3, float[] fArr, int i4, long j) {
            nativeOnTextureFrameCaptured(this.nativeCapturer, i, i2, i3, fArr, i4, j);
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onFrameCaptured(tvi.webrtc.VideoFrame videoFrame) {
            tvi.webrtc.VideoFrame.Buffer buffer = videoFrame.getBuffer();
            nativeOnFrameCaptured(this.nativeCapturer, buffer.getWidth(), buffer.getHeight(), videoFrame.getTimestampNs(), videoFrame.getRotation(), buffer);
        }
    }
}
