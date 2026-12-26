package com.twilio.video;

import android.content.Context;
import android.hardware.camera2.CaptureRequest;
import android.os.Build;
import android.os.Handler;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import tvi.webrtc.Camera2Enumerator;
import tvi.webrtc.Camera2Session;
import tvi.webrtc.CameraEnumerationAndroid;
import tvi.webrtc.CameraVideoCapturer;
import tvi.webrtc.SurfaceTextureHelper;

/* JADX INFO: loaded from: classes.dex */
public class Camera2Capturer implements VideoCapturer {
    private static final String CAMERA_SWITCH_PENDING_ERROR_MESSAGE = "Camera switch already in progress.";
    private static final Logger logger = Logger.getLogger(Camera2Capturer.class);
    private final Context applicationContext;
    private final Camera2Enumerator camera2Enumerator;
    private Camera2Session camera2Session;
    private final CameraVideoCapturer.CameraEventsHandler cameraEventsHandler;
    private String cameraId;
    private final CameraVideoCapturer.CameraSwitchHandler cameraSwitchHandler;
    private final AtomicBoolean captureRequestUpdatePending;
    private CaptureRequestUpdater captureRequestUpdater;
    private final Handler handler;
    private final Listener listener;
    private final tvi.webrtc.VideoCapturer.CapturerObserver observerAdapter;
    private String pendingCameraId;
    private State state;
    private final Object stateLock;
    private final Map<String, List<VideoFormat>> supportedFormatsMap;
    private SurfaceTextureHelper surfaceTextureHelper;
    private VideoCapturer.Listener videoCapturerListener;
    private tvi.webrtc.Camera2Capturer webrtcCamera2Capturer;

    public interface Listener {
        void onCameraSwitched(String str);

        void onError(Exception exception);

        void onFirstFrameAvailable();
    }

    private enum State {
        IDLE,
        STARTING,
        RUNNING,
        STOPPING
    }

    @Override // com.twilio.video.VideoCapturer
    public boolean isScreencast() {
        return false;
    }

    /* JADX INFO: renamed from: com.twilio.video.Camera2Capturer$1, reason: invalid class name */
    class AnonymousClass1 implements CameraVideoCapturer.CameraEventsHandler {
        @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
        public void onCameraClosed() {
        }

        @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
        public void onCameraDisconnected() {
        }

        @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
        public void onCameraOpening(String str) {
        }

        AnonymousClass1() {
        }

        @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
        public void onCameraError(final String str) {
            Camera2Capturer.this.handler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m102lambda$onCameraError$0$comtwiliovideoCamera2Capturer$1(str);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onCameraError$0$com-twilio-video-Camera2Capturer$1, reason: not valid java name */
        /* synthetic */ void m102lambda$onCameraError$0$comtwiliovideoCamera2Capturer$1(String str) {
            Camera2Capturer.this.listener.onError(new Exception(2, str));
        }

        @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
        public void onCameraFreezed(final String str) {
            Camera2Capturer.logger.e("Camera froze.");
            Camera2Capturer.this.handler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m103lambda$onCameraFreezed$1$comtwiliovideoCamera2Capturer$1(str);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onCameraFreezed$1$com-twilio-video-Camera2Capturer$1, reason: not valid java name */
        /* synthetic */ void m103lambda$onCameraFreezed$1$comtwiliovideoCamera2Capturer$1(String str) {
            Camera2Capturer.this.listener.onError(new Exception(0, str));
        }

        @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
        public void onFirstFrameAvailable() {
            Handler handler = Camera2Capturer.this.handler;
            final Listener listener = Camera2Capturer.this.listener;
            listener.getClass();
            handler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$1$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    listener.onFirstFrameAvailable();
                }
            });
        }
    }

    /* JADX INFO: renamed from: com.twilio.video.Camera2Capturer$3, reason: invalid class name */
    class AnonymousClass3 implements CameraVideoCapturer.CameraSwitchHandler {
        AnonymousClass3() {
        }

        @Override // tvi.webrtc.CameraVideoCapturer.CameraSwitchHandler
        public void onCameraSwitchDone(boolean z) {
            synchronized (Camera2Capturer.this) {
                Camera2Capturer camera2Capturer = Camera2Capturer.this;
                camera2Capturer.cameraId = camera2Capturer.pendingCameraId;
                Camera2Capturer.this.pendingCameraId = null;
            }
            Camera2Capturer.this.handler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$3$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m104lambda$onCameraSwitchDone$0$comtwiliovideoCamera2Capturer$3();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onCameraSwitchDone$0$com-twilio-video-Camera2Capturer$3, reason: not valid java name */
        /* synthetic */ void m104lambda$onCameraSwitchDone$0$comtwiliovideoCamera2Capturer$3() {
            Camera2Capturer.this.listener.onCameraSwitched(Camera2Capturer.this.cameraId);
        }

        @Override // tvi.webrtc.CameraVideoCapturer.CameraSwitchHandler
        public void onCameraSwitchError(final String str) {
            Camera2Capturer.logger.e("Failed to switch to camera with ID: " + Camera2Capturer.this.pendingCameraId);
            synchronized (Camera2Capturer.this) {
                Camera2Capturer.this.pendingCameraId = null;
            }
            Camera2Capturer.this.handler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$3$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m105lambda$onCameraSwitchError$1$comtwiliovideoCamera2Capturer$3(str);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onCameraSwitchError$1$com-twilio-video-Camera2Capturer$3, reason: not valid java name */
        /* synthetic */ void m105lambda$onCameraSwitchError$1$comtwiliovideoCamera2Capturer$3(String str) {
            Camera2Capturer.this.listener.onError(new Exception(1, str));
        }
    }

    public static boolean isSupported(Context context) {
        Preconditions.checkNotNull(context, "Context must not be null");
        return Camera2Enumerator.isSupported(context);
    }

    public Camera2Capturer(Context context, String str, Listener listener) {
        this(context, str, listener, Util.createCallbackHandler());
    }

    Camera2Capturer(Context context, String str, Listener listener, Handler handler) {
        this.stateLock = new Object();
        this.state = State.IDLE;
        this.supportedFormatsMap = new HashMap();
        this.captureRequestUpdatePending = new AtomicBoolean(false);
        this.cameraEventsHandler = new AnonymousClass1();
        this.observerAdapter = new tvi.webrtc.VideoCapturer.CapturerObserver() { // from class: com.twilio.video.Camera2Capturer.2
            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public /* synthetic */ void onByteBufferFrameCaptured(byte[] bArr, int i, int i2, int i3, long j) {
                tvi.webrtc.VideoCapturer.CapturerObserver.CC.$default$onByteBufferFrameCaptured(this, bArr, i, i2, i3, j);
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public /* synthetic */ void onTextureFrameCaptured(int i, int i2, int i3, float[] fArr, int i4, long j) {
                tvi.webrtc.VideoCapturer.CapturerObserver.CC.$default$onTextureFrameCaptured(this, i, i2, i3, fArr, i4, j);
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public void onCapturerStarted(boolean z) {
                Camera2Capturer.this.videoCapturerListener.onCapturerStarted(z);
                Camera2Capturer camera2Capturer = Camera2Capturer.this;
                camera2Capturer.camera2Session = (Camera2Session) camera2Capturer.webrtcCamera2Capturer.getCameraSession();
                synchronized (Camera2Capturer.this.stateLock) {
                    Camera2Capturer.this.state = State.RUNNING;
                    if (Camera2Capturer.this.captureRequestUpdater != null) {
                        Camera2Capturer camera2Capturer2 = Camera2Capturer.this;
                        camera2Capturer2.m101lambda$updateCaptureRequest$1$comtwiliovideoCamera2Capturer(camera2Capturer2.captureRequestUpdater);
                        Camera2Capturer.this.captureRequestUpdater = null;
                    }
                }
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public void onCapturerStopped() {
                synchronized (Camera2Capturer.this.stateLock) {
                    Camera2Capturer.this.state = State.IDLE;
                }
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public void onFrameCaptured(tvi.webrtc.VideoFrame videoFrame) {
                tvi.webrtc.VideoFrame.Buffer buffer = videoFrame.getBuffer();
                Camera2Capturer.this.videoCapturerListener.onFrameCaptured(new VideoFrame(videoFrame, new VideoDimensions(buffer.getWidth(), buffer.getHeight()), VideoFrame.RotationAngle.fromInt(videoFrame.getRotation())));
            }
        };
        this.cameraSwitchHandler = new AnonymousClass3();
        Preconditions.checkState(true, "Camera2Capturer unavailable for " + Build.VERSION.SDK_INT);
        Preconditions.checkNotNull(context, "Context must not be null");
        Preconditions.checkState(isSupported(context), "Camera2Capturer is not supported on this device");
        Preconditions.checkNotNull(str, "Camera ID must not be null");
        Preconditions.checkNotNull(listener, "Listener must not be null");
        Preconditions.checkArgument(!str.isEmpty(), "Camera ID must not be empty");
        Context applicationContext = context.getApplicationContext();
        this.applicationContext = applicationContext;
        this.camera2Enumerator = new Camera2Enumerator(applicationContext);
        this.cameraId = str;
        this.listener = listener;
        this.handler = handler;
    }

    @Override // com.twilio.video.VideoCapturer
    public synchronized List<VideoFormat> getSupportedFormats() {
        List<VideoFormat> listConvertToVideoFormats;
        checkCapturerState();
        listConvertToVideoFormats = this.supportedFormatsMap.get(this.cameraId);
        if (listConvertToVideoFormats == null) {
            listConvertToVideoFormats = convertToVideoFormats(this.camera2Enumerator.getSupportedFormats(this.cameraId));
            this.supportedFormatsMap.put(this.cameraId, listConvertToVideoFormats);
        }
        return listConvertToVideoFormats;
    }

    @Override // com.twilio.video.VideoCapturer
    public void startCapture(VideoFormat videoFormat, VideoCapturer.Listener listener) {
        checkCapturerState();
        synchronized (this.stateLock) {
            this.state = State.STARTING;
        }
        tvi.webrtc.Camera2Capturer camera2Capturer = (tvi.webrtc.Camera2Capturer) this.camera2Enumerator.createCapturer(this.cameraId, this.cameraEventsHandler);
        this.webrtcCamera2Capturer = camera2Capturer;
        this.videoCapturerListener = listener;
        camera2Capturer.initialize(this.surfaceTextureHelper, this.applicationContext, this.observerAdapter);
        this.webrtcCamera2Capturer.startCapture(videoFormat.dimensions.width, videoFormat.dimensions.height, videoFormat.framerate);
    }

    @Override // com.twilio.video.VideoCapturer
    public void stopCapture() {
        if (this.webrtcCamera2Capturer != null) {
            synchronized (this.stateLock) {
                this.state = State.STOPPING;
            }
            this.webrtcCamera2Capturer.stopCapture();
            this.webrtcCamera2Capturer.dispose();
            this.webrtcCamera2Capturer = null;
        }
    }

    public synchronized String getCameraId() {
        return this.cameraId;
    }

    public synchronized void switchCamera(String str) {
        Preconditions.checkNotNull(str, "Camera ID must not be null");
        boolean z = true;
        Preconditions.checkArgument(!str.isEmpty(), "Camera ID must not be empty");
        if (str.equals(this.cameraId)) {
            z = false;
        }
        Preconditions.checkArgument(z, "Camera ID must be different from current camera ID");
        Preconditions.checkArgument(Camera2Utils.cameraIdSupported(this.applicationContext, str), "Camera ID %s is not supported or could not be validated", str);
        synchronized (this.stateLock) {
            if (this.state != State.IDLE) {
                if (this.pendingCameraId == null) {
                    this.pendingCameraId = str;
                    this.webrtcCamera2Capturer.switchCamera(str, this.cameraSwitchHandler);
                } else {
                    this.handler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.m100lambda$switchCamera$0$comtwiliovideoCamera2Capturer();
                        }
                    });
                }
            } else {
                this.cameraId = str;
                this.listener.onCameraSwitched(str);
            }
        }
    }

    /* JADX INFO: renamed from: lambda$switchCamera$0$com-twilio-video-Camera2Capturer, reason: not valid java name */
    /* synthetic */ void m100lambda$switchCamera$0$comtwiliovideoCamera2Capturer() {
        this.listener.onError(new Exception(1, CAMERA_SWITCH_PENDING_ERROR_MESSAGE));
    }

    public synchronized boolean updateCaptureRequest(final CaptureRequestUpdater captureRequestUpdater) {
        synchronized (this.stateLock) {
            if (this.state == State.RUNNING) {
                if (!this.captureRequestUpdatePending.get()) {
                    this.captureRequestUpdatePending.set(true);
                    return this.camera2Session.cameraThreadHandler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.m101lambda$updateCaptureRequest$1$comtwiliovideoCamera2Capturer(captureRequestUpdater);
                        }
                    });
                }
                logger.w("Parameters will not be applied with parameter update pending");
                return false;
            }
            logger.i("Camera2Capturer is not running. The CaptureRequest update will be applied when it is resumed");
            this.captureRequestUpdater = captureRequestUpdater;
            return true;
        }
    }

    void setSurfaceTextureHelper(SurfaceTextureHelper surfaceTextureHelper) {
        this.surfaceTextureHelper = surfaceTextureHelper;
    }

    private void checkCapturerState() {
        Preconditions.checkState(Util.permissionGranted(this.applicationContext, "android.permission.CAMERA"), "CAMERA permission must be granted to create videotrack with Camera2Capturer");
        Preconditions.checkState(Camera2Utils.cameraIdSupported(this.applicationContext, this.cameraId), "Camera ID %s is not supported or could not be validated", this.cameraId);
    }

    private void reportError(final Exception exception) {
        logger.e(exception.getMessage(), exception);
        this.handler.post(new Runnable() { // from class: com.twilio.video.Camera2Capturer$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m99lambda$reportError$2$comtwiliovideoCamera2Capturer(exception);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$reportError$2$com-twilio-video-Camera2Capturer, reason: not valid java name */
    /* synthetic */ void m99lambda$reportError$2$comtwiliovideoCamera2Capturer(Exception exception) {
        this.listener.onError(exception);
    }

    private List<VideoFormat> convertToVideoFormats(List<CameraEnumerationAndroid.CaptureFormat> list) {
        ArrayList arrayList = new ArrayList(list.size());
        for (CameraEnumerationAndroid.CaptureFormat captureFormat : list) {
            arrayList.add(new VideoFormat(new VideoDimensions(captureFormat.width, captureFormat.height), (captureFormat.framerate.max + 999) / 1000, VideoPixelFormat.NV21));
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: updateCaptureRequestOnCameraThread, reason: merged with bridge method [inline-methods] */
    public void m101lambda$updateCaptureRequest$1$comtwiliovideoCamera2Capturer(CaptureRequestUpdater captureRequestUpdater) {
        Preconditions.checkNotNull(captureRequestUpdater, "captureRequestUpdate must not be null");
        synchronized (this.stateLock) {
            if (this.state == State.RUNNING) {
                logger.i("Applying custom capture request");
                this.camera2Session.checkIsOnCameraThread();
                CaptureRequest.Builder builderConfigureCaptureRequestBuilder = this.camera2Session.configureCaptureRequestBuilder();
                if (builderConfigureCaptureRequestBuilder == null) {
                    reportError(new Exception(3, "Failed to create capture request builder"));
                    this.captureRequestUpdatePending.set(false);
                    return;
                } else {
                    captureRequestUpdater.apply(builderConfigureCaptureRequestBuilder);
                    if (!this.camera2Session.setSessionRepeatingRequest(builderConfigureCaptureRequestBuilder)) {
                        reportError(new Exception(3, "Failed to set session repeating request"));
                        this.captureRequestUpdatePending.set(false);
                        return;
                    }
                }
            } else {
                logger.w("Attempted to update camera parameters while camera capturer is not running");
            }
            this.captureRequestUpdatePending.set(false);
        }
    }

    public static class Exception extends TwilioException {
        public static final int CAMERA_FROZE = 0;
        public static final int CAMERA_SWITCH_FAILED = 1;
        public static final int CAPTURE_REQUEST_UPDATE_FAILED = 3;
        public static final int UNKNOWN = 2;

        @Retention(RetentionPolicy.SOURCE)
        public @interface Code {
        }

        Exception(int i, String str, String str2) {
            super(i, str, str2);
        }

        Exception(int i, String str) {
            this(i, str, null);
        }
    }
}
