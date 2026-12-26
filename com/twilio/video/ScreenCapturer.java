package com.twilio.video;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjection;
import android.os.Build;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.List;
import tvi.webrtc.ScreenCapturerAndroid;
import tvi.webrtc.SurfaceTextureHelper;

/* JADX INFO: loaded from: classes.dex */
public class ScreenCapturer implements VideoCapturer {
    private static final int SCREENCAPTURE_FRAME_RATE = 30;
    private static final Logger logger = Logger.getLogger(ScreenCapturer.class);
    private VideoCapturer.Listener capturerListener;
    private final Context context;
    private boolean firstFrameReported;
    private final Handler listenerHandler;
    private final MediaProjection.Callback mediaProjectionCallback = new MediaProjection.Callback() { // from class: com.twilio.video.ScreenCapturer.1
        @Override // android.media.projection.MediaProjection.Callback
        public void onStop() {
            super.onStop();
            ScreenCapturer.logger.d("media projection stopped");
        }
    };
    private final tvi.webrtc.VideoCapturer.CapturerObserver observerAdapter = new AnonymousClass2();
    private VideoFrame.RotationAngle orientation;
    private final Intent screenCaptureIntentData;
    private final int screenCaptureIntentResult;
    private final Listener screenCapturerListener;
    private SurfaceTextureHelper surfaceTextureHelper;
    private VideoDimensions videoDimensions;
    private ScreenCapturerAndroid webRtcScreenCapturer;

    public interface Listener {
        void onFirstFrameAvailable();

        void onScreenCaptureError(String str);
    }

    @Override // com.twilio.video.VideoCapturer
    public boolean isScreencast() {
        return true;
    }

    /* JADX INFO: renamed from: com.twilio.video.ScreenCapturer$2, reason: invalid class name */
    class AnonymousClass2 implements tvi.webrtc.VideoCapturer.CapturerObserver {
        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public /* synthetic */ void onByteBufferFrameCaptured(byte[] bArr, int i, int i2, int i3, long j) {
            tvi.webrtc.VideoCapturer.CapturerObserver.CC.$default$onByteBufferFrameCaptured(this, bArr, i, i2, i3, j);
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public /* synthetic */ void onTextureFrameCaptured(int i, int i2, int i3, float[] fArr, int i4, long j) {
            tvi.webrtc.VideoCapturer.CapturerObserver.CC.$default$onTextureFrameCaptured(this, i, i2, i3, fArr, i4, j);
        }

        AnonymousClass2() {
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onCapturerStarted(boolean z) {
            ScreenCapturer.logger.d("screen capturer started");
            if (!z && ScreenCapturer.this.screenCapturerListener != null) {
                ScreenCapturer.this.listenerHandler.post(new Runnable() { // from class: com.twilio.video.ScreenCapturer$2$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m156lambda$onCapturerStarted$0$comtwiliovideoScreenCapturer$2();
                    }
                });
            }
            ScreenCapturer.this.capturerListener.onCapturerStarted(z);
        }

        /* JADX INFO: renamed from: lambda$onCapturerStarted$0$com-twilio-video-ScreenCapturer$2, reason: not valid java name */
        /* synthetic */ void m156lambda$onCapturerStarted$0$comtwiliovideoScreenCapturer$2() {
            ScreenCapturer.this.screenCapturerListener.onScreenCaptureError("Failed to start screen capturer");
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onCapturerStopped() {
            ScreenCapturer.logger.d("screen capturer stopped");
        }

        @Override // tvi.webrtc.VideoCapturer.CapturerObserver
        public void onFrameCaptured(tvi.webrtc.VideoFrame videoFrame) {
            if (!ScreenCapturer.this.firstFrameReported) {
                if (ScreenCapturer.this.screenCapturerListener != null) {
                    Handler handler = ScreenCapturer.this.listenerHandler;
                    final Listener listener = ScreenCapturer.this.screenCapturerListener;
                    listener.getClass();
                    handler.post(new Runnable() { // from class: com.twilio.video.ScreenCapturer$2$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            listener.onFirstFrameAvailable();
                        }
                    });
                }
                ScreenCapturer.this.firstFrameReported = true;
            }
            tvi.webrtc.VideoFrame.Buffer buffer = videoFrame.getBuffer();
            ScreenCapturer.this.videoDimensions = new VideoDimensions(buffer.getWidth(), buffer.getHeight());
            VideoFrame.RotationAngle rotationAngleFromInt = VideoFrame.RotationAngle.fromInt(ScreenCapturer.this.getDeviceOrientation());
            ScreenCapturer.this.capturerListener.onFrameCaptured(new VideoFrame(videoFrame, ScreenCapturer.this.videoDimensions, ScreenCapturer.this.orientation));
            ScreenCapturer screenCapturer = ScreenCapturer.this;
            if (screenCapturer.updateCaptureDimensions(screenCapturer.orientation, rotationAngleFromInt)) {
                ScreenCapturer.logger.d("Swapping width and height of frame due to orientation");
                ScreenCapturer.this.orientation = rotationAngleFromInt;
                ScreenCapturer.this.webRtcScreenCapturer.changeCaptureFormat(buffer.getHeight(), buffer.getWidth(), 30);
            }
        }
    }

    public ScreenCapturer(Context context, int i, Intent intent, Listener listener) {
        Preconditions.checkState(true, "Screen capturing unavailable for " + Build.VERSION.SDK_INT);
        Preconditions.checkNotNull(context, "context must not be null");
        Preconditions.checkNotNull(intent, "intent must not be null");
        this.context = context;
        this.screenCaptureIntentData = intent;
        this.screenCaptureIntentResult = i;
        this.screenCapturerListener = listener;
        this.listenerHandler = Util.createCallbackHandler();
        this.orientation = VideoFrame.RotationAngle.fromInt(getDeviceOrientation());
    }

    @Override // com.twilio.video.VideoCapturer
    public synchronized List<VideoFormat> getSupportedFormats() {
        ArrayList arrayList;
        arrayList = new ArrayList();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) this.context.getSystemService("window")).getDefaultDisplay().getRealMetrics(displayMetrics);
        arrayList.add(new VideoFormat(new VideoDimensions(displayMetrics.widthPixels, displayMetrics.heightPixels), 30, VideoPixelFormat.RGBA_8888));
        return arrayList;
    }

    @Override // com.twilio.video.VideoCapturer
    public void startCapture(VideoFormat videoFormat, VideoCapturer.Listener listener) {
        this.capturerListener = listener;
        this.firstFrameReported = false;
        if (this.screenCaptureIntentResult != -1) {
            if (this.screenCapturerListener != null) {
                this.listenerHandler.post(new Runnable() { // from class: com.twilio.video.ScreenCapturer$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m155lambda$startCapture$0$comtwiliovideoScreenCapturer();
                    }
                });
            }
            listener.onCapturerStarted(false);
        } else {
            ScreenCapturerAndroid screenCapturerAndroid = new ScreenCapturerAndroid(this.screenCaptureIntentData, this.mediaProjectionCallback);
            this.webRtcScreenCapturer = screenCapturerAndroid;
            screenCapturerAndroid.initialize(this.surfaceTextureHelper, this.context, this.observerAdapter);
            this.webRtcScreenCapturer.startCapture(videoFormat.dimensions.width, videoFormat.dimensions.height, videoFormat.framerate);
        }
    }

    /* JADX INFO: renamed from: lambda$startCapture$0$com-twilio-video-ScreenCapturer, reason: not valid java name */
    /* synthetic */ void m155lambda$startCapture$0$comtwiliovideoScreenCapturer() {
        this.screenCapturerListener.onScreenCaptureError("MediaProjection permissions must be granted to start ScreenCapturer");
    }

    @Override // com.twilio.video.VideoCapturer
    public void stopCapture() {
        Logger logger2 = logger;
        logger2.d("stopCapture");
        ScreenCapturerAndroid screenCapturerAndroid = this.webRtcScreenCapturer;
        if (screenCapturerAndroid != null) {
            screenCapturerAndroid.stopCapture();
            this.webRtcScreenCapturer.dispose();
            this.webRtcScreenCapturer = null;
        }
        logger2.d("stopCapture done");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getDeviceOrientation() {
        int rotation = ((WindowManager) this.context.getSystemService("window")).getDefaultDisplay().getRotation();
        if (rotation == 1) {
            return 90;
        }
        if (rotation != 2) {
            return rotation != 3 ? 0 : 270;
        }
        return 180;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateCaptureDimensions(VideoFrame.RotationAngle rotationAngle, VideoFrame.RotationAngle rotationAngle2) {
        if (rotationAngle == rotationAngle2 || Math.abs(rotationAngle.getValue() - rotationAngle2.getValue()) == 180) {
            logger.d("No orientation change detected");
            return false;
        }
        logger.d("Orientation change detected");
        return true;
    }

    void setSurfaceTextureHelper(SurfaceTextureHelper surfaceTextureHelper) {
        this.surfaceTextureHelper = surfaceTextureHelper;
    }

    VideoDimensions getVideoDimensions() {
        return this.videoDimensions;
    }
}
