package com.twilio.video;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.hardware.Camera;
import android.os.Build;
import android.os.Handler;
import android.view.WindowManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import tvi.webrtc.Camera1Capturer;
import tvi.webrtc.Camera1Session;
import tvi.webrtc.CameraVideoCapturer;
import tvi.webrtc.SurfaceTextureHelper;
import tvi.webrtc.ThreadUtils;

/* JADX INFO: loaded from: classes.dex */
public class CameraCapturer implements VideoCapturer {
    private static final String CAMERA_CLOSED_FAILED = "Failed to close camera";
    private static final int CAMERA_CLOSED_TIMEOUT_MS = 3000;
    public static final int ERROR_CAMERA_FREEZE = 0;
    public static final int ERROR_CAMERA_PERMISSION_NOT_GRANTED = 3;
    public static final int ERROR_CAMERA_SERVER_STOPPED = 1;
    public static final int ERROR_CAMERA_SWITCH_FAILED = 5;
    private static final String ERROR_MESSAGE_CAMERA_SERVER_DIED = "Camera server died!";
    private static final String ERROR_MESSAGE_UNKNOWN = "Camera error:";
    public static final int ERROR_UNKNOWN = 6;
    public static final int ERROR_UNSUPPORTED_SOURCE = 2;
    private static final Logger logger = Logger.getLogger(CameraCapturer.class);
    private Camera1Session camera1Session;
    private CountDownLatch cameraClosed;
    private final CameraVideoCapturer.CameraEventsHandler cameraEventsHandler;
    private CameraParameterUpdater cameraParameterUpdater;
    private CameraSource cameraSource;
    private final CameraVideoCapturer.CameraSwitchHandler cameraSwitchHandler;
    private final Context context;
    private final CameraCapturerFormatProvider formatProvider;
    private Listener listener;
    private final tvi.webrtc.VideoCapturer.CapturerObserver observerAdapter;
    private final AtomicBoolean parameterUpdatePending;
    private PictureListener pictureListener;
    private final AtomicBoolean picturePending;
    private State state;
    private final Object stateLock;
    private SurfaceTextureHelper surfaceTextureHelper;
    private VideoCapturer.Listener videoCapturerListener;
    private Camera1Capturer webRtcCameraCapturer;

    public enum CameraSource {
        FRONT_CAMERA,
        BACK_CAMERA
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface Error {
    }

    public interface Listener {
        void onCameraSwitched();

        void onError(int i);

        void onFirstFrameAvailable();
    }

    public interface PictureListener {
        void onPictureTaken(byte[] bArr);

        void onShutter();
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

    public static boolean isSourceAvailable(CameraSource cameraSource) {
        Preconditions.checkNotNull(cameraSource, "Camera source must not be null");
        return isSourceAvailable(new CameraCapturerFormatProvider(), cameraSource);
    }

    static boolean isSourceAvailable(CameraCapturerFormatProvider cameraCapturerFormatProvider, CameraSource cameraSource) {
        return cameraCapturerFormatProvider.getCameraId(cameraSource) != -1;
    }

    public CameraCapturer(Context context, CameraSource cameraSource) {
        this(context, cameraSource, null);
    }

    public CameraCapturer(Context context, CameraSource cameraSource, Listener listener) {
        this(context, cameraSource, listener, new CameraCapturerFormatProvider());
    }

    CameraCapturer(Context context, CameraSource cameraSource, Listener listener, CameraCapturerFormatProvider cameraCapturerFormatProvider) {
        this.stateLock = new Object();
        this.state = State.IDLE;
        this.picturePending = new AtomicBoolean(false);
        this.parameterUpdatePending = new AtomicBoolean(false);
        this.observerAdapter = new tvi.webrtc.VideoCapturer.CapturerObserver() { // from class: com.twilio.video.CameraCapturer.1
            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public /* synthetic */ void onByteBufferFrameCaptured(byte[] bArr, int i, int i2, int i3, long j) {
                tvi.webrtc.VideoCapturer.CapturerObserver.CC.$default$onByteBufferFrameCaptured(this, bArr, i, i2, i3, j);
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public void onCapturerStopped() {
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public /* synthetic */ void onTextureFrameCaptured(int i, int i2, int i3, float[] fArr, int i4, long j) {
                tvi.webrtc.VideoCapturer.CapturerObserver.CC.$default$onTextureFrameCaptured(this, i, i2, i3, fArr, i4, j);
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public void onCapturerStarted(boolean z) {
                CameraCapturer.this.videoCapturerListener.onCapturerStarted(z);
                CameraCapturer cameraCapturer = CameraCapturer.this;
                cameraCapturer.camera1Session = cameraCapturer.webRtcCameraCapturer.getCameraSession();
                synchronized (CameraCapturer.this.stateLock) {
                    if (CameraCapturer.this.state != State.STARTING) {
                        CameraCapturer.logger.w("Attempted to transition from " + CameraCapturer.this.state + " to RUNNING");
                    } else {
                        CameraCapturer.this.state = State.RUNNING;
                        if (CameraCapturer.this.cameraParameterUpdater != null) {
                            CameraCapturer cameraCapturer2 = CameraCapturer.this;
                            cameraCapturer2.m109lambda$updateCameraParameters$0$comtwiliovideoCameraCapturer(cameraCapturer2.cameraParameterUpdater);
                            CameraCapturer.this.cameraParameterUpdater = null;
                        }
                        if (CameraCapturer.this.pictureListener != null) {
                            CameraCapturer cameraCapturer3 = CameraCapturer.this;
                            cameraCapturer3.takePicture(cameraCapturer3.pictureListener);
                            CameraCapturer.this.pictureListener = null;
                        }
                    }
                }
            }

            @Override // tvi.webrtc.VideoCapturer.CapturerObserver
            public void onFrameCaptured(tvi.webrtc.VideoFrame videoFrame) {
                tvi.webrtc.VideoFrame.Buffer buffer = videoFrame.getBuffer();
                CameraCapturer.this.videoCapturerListener.onFrameCaptured(new VideoFrame(videoFrame, new VideoDimensions(buffer.getWidth(), buffer.getHeight()), VideoFrame.RotationAngle.fromInt(videoFrame.getRotation())));
            }
        };
        this.cameraEventsHandler = new CameraVideoCapturer.CameraEventsHandler() { // from class: com.twilio.video.CameraCapturer.2
            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraDisconnected() {
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraOpening(String str) {
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraError(String str) {
                if (CameraCapturer.this.listener != null) {
                    if (str.equals(CameraCapturer.ERROR_MESSAGE_CAMERA_SERVER_DIED)) {
                        CameraCapturer.logger.e("Camera server stopped.");
                        CameraCapturer.this.listener.onError(1);
                    } else if (str.contains(CameraCapturer.ERROR_MESSAGE_UNKNOWN)) {
                        CameraCapturer.logger.e("Unknown camera error occurred.");
                        CameraCapturer.this.listener.onError(6);
                    }
                }
                synchronized (CameraCapturer.this.stateLock) {
                    CameraCapturer.this.state = State.IDLE;
                }
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraFreezed(String str) {
                CameraCapturer.logger.e("Camera froze.");
                if (CameraCapturer.this.listener != null) {
                    CameraCapturer.this.listener.onError(0);
                }
                synchronized (CameraCapturer.this.stateLock) {
                    CameraCapturer.this.state = State.IDLE;
                }
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onFirstFrameAvailable() {
                if (CameraCapturer.this.listener != null) {
                    CameraCapturer.this.listener.onFirstFrameAvailable();
                }
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraClosed() {
                synchronized (CameraCapturer.this.stateLock) {
                    if (CameraCapturer.this.state == State.STOPPING) {
                        CameraCapturer.this.camera1Session = null;
                        CameraCapturer.this.cameraClosed.countDown();
                    }
                }
            }
        };
        this.cameraSwitchHandler = new CameraVideoCapturer.CameraSwitchHandler() { // from class: com.twilio.video.CameraCapturer.3
            @Override // tvi.webrtc.CameraVideoCapturer.CameraSwitchHandler
            public void onCameraSwitchDone(boolean z) {
                synchronized (CameraCapturer.this) {
                    CameraCapturer cameraCapturer = CameraCapturer.this;
                    cameraCapturer.cameraSource = cameraCapturer.cameraSource == CameraSource.FRONT_CAMERA ? CameraSource.BACK_CAMERA : CameraSource.FRONT_CAMERA;
                }
                if (CameraCapturer.this.listener != null) {
                    CameraCapturer.this.listener.onCameraSwitched();
                }
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraSwitchHandler
            public void onCameraSwitchError(String str) {
                CameraCapturer.logger.e("Failed to switch to camera source " + CameraCapturer.this.cameraSource);
                if (CameraCapturer.this.listener != null) {
                    CameraCapturer.this.listener.onError(5);
                }
                synchronized (CameraCapturer.this.stateLock) {
                    CameraCapturer.this.state = State.IDLE;
                }
            }
        };
        Preconditions.checkNotNull(context, "Context must not be null");
        Preconditions.checkNotNull(cameraSource, "Camera source must not be null");
        Preconditions.checkArgument(isSourceAvailable(cameraCapturerFormatProvider, cameraSource), String.format("%s is not supported on this device", cameraSource));
        this.context = context;
        this.cameraSource = cameraSource;
        this.listener = listener;
        this.formatProvider = cameraCapturerFormatProvider;
    }

    @Override // com.twilio.video.VideoCapturer
    public synchronized List<VideoFormat> getSupportedFormats() {
        List<VideoFormat> supportedFormats;
        Preconditions.checkState(Util.permissionGranted(this.context, "android.permission.CAMERA"), "CAMERA permission must be granted to create videotrack with CameraCapturer");
        supportedFormats = this.formatProvider.getSupportedFormats(this.cameraSource);
        Preconditions.checkState(!supportedFormats.isEmpty(), "Supported formats could not be retrieved because an error occurred connecting to the camera service");
        return supportedFormats;
    }

    @Override // com.twilio.video.VideoCapturer
    public void startCapture(VideoFormat videoFormat, VideoCapturer.Listener listener) {
        if (createWebRtcCameraCapturer()) {
            synchronized (this.stateLock) {
                this.state = State.STARTING;
            }
            this.videoCapturerListener = listener;
            this.webRtcCameraCapturer.initialize(this.surfaceTextureHelper, this.context, this.observerAdapter);
            this.webRtcCameraCapturer.startCapture(videoFormat.dimensions.width, videoFormat.dimensions.height, videoFormat.framerate);
            return;
        }
        logger.e("Failed to startCapture");
        listener.onCapturerStarted(false);
    }

    @Override // com.twilio.video.VideoCapturer
    public void stopCapture() {
        if (this.webRtcCameraCapturer != null) {
            synchronized (this.stateLock) {
                this.state = State.STOPPING;
                this.cameraClosed = new CountDownLatch(1);
            }
            this.webRtcCameraCapturer.stopCapture();
            this.webRtcCameraCapturer.dispose();
            this.webRtcCameraCapturer = null;
            if (!ThreadUtils.awaitUninterruptibly(this.cameraClosed, TestUtils.THREE_SECONDS)) {
                logger.e("Camera closed event not received");
            }
            synchronized (this.stateLock) {
                this.cameraClosed = null;
                this.state = State.IDLE;
            }
        }
    }

    public synchronized CameraSource getCameraSource() {
        return this.cameraSource;
    }

    public synchronized void switchCamera() {
        CameraSource cameraSource = this.cameraSource == CameraSource.FRONT_CAMERA ? CameraSource.BACK_CAMERA : CameraSource.FRONT_CAMERA;
        if (!isSourceAvailable(this.formatProvider, cameraSource)) {
            logger.w(String.format("Cannot switch to unsupported camera source %s", cameraSource));
            return;
        }
        synchronized (this.stateLock) {
            if (this.state != State.IDLE) {
                this.webRtcCameraCapturer.switchCamera(this.cameraSwitchHandler);
            } else {
                this.cameraSource = cameraSource;
                Listener listener = this.listener;
                if (listener != null) {
                    listener.onCameraSwitched();
                }
            }
        }
    }

    public synchronized boolean updateCameraParameters(final CameraParameterUpdater cameraParameterUpdater) {
        synchronized (this.stateLock) {
            if (this.state == State.RUNNING) {
                if (!this.parameterUpdatePending.get()) {
                    this.parameterUpdatePending.set(true);
                    return this.camera1Session.cameraThreadHandler.post(new Runnable() { // from class: com.twilio.video.CameraCapturer$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.m109lambda$updateCameraParameters$0$comtwiliovideoCameraCapturer(cameraParameterUpdater);
                        }
                    });
                }
                logger.w("Parameters will not be applied with parameter update pending");
                return false;
            }
            logger.i("Camera capturer is not running. Parameters will be applied when camera capturer is resumed");
            this.cameraParameterUpdater = cameraParameterUpdater;
            return true;
        }
    }

    public synchronized boolean takePicture(final PictureListener pictureListener) {
        Preconditions.checkNotNull(pictureListener);
        synchronized (this.stateLock) {
            if (this.state == State.RUNNING) {
                if (!this.picturePending.get()) {
                    this.picturePending.set(true);
                    final Handler handlerCreateCallbackHandler = Util.createCallbackHandler();
                    return this.camera1Session.cameraThreadHandler.post(new Runnable() { // from class: com.twilio.video.CameraCapturer$$ExternalSyntheticLambda5
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.m107lambda$takePicture$1$comtwiliovideoCameraCapturer(handlerCreateCallbackHandler, pictureListener);
                        }
                    });
                }
                logger.w("Picture cannot be taken while picture is pending");
                return false;
            }
            logger.i("Camera capturer is not running. Picture request will be serviced when camera capturer is resumed");
            this.pictureListener = pictureListener;
            return true;
        }
    }

    void setSurfaceTextureHelper(SurfaceTextureHelper surfaceTextureHelper) {
        this.surfaceTextureHelper = surfaceTextureHelper;
    }

    private List<VideoFormat> defaultFormats() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new VideoFormat(new VideoDimensions(VideoDimensions.VGA_VIDEO_WIDTH, 480), 30, VideoPixelFormat.NV21));
        return arrayList;
    }

    private boolean createWebRtcCameraCapturer() {
        if (!Util.permissionGranted(this.context, "android.permission.CAMERA")) {
            logger.e("CAMERA permission must be granted to start capturer");
            Listener listener = this.listener;
            if (listener != null) {
                listener.onError(3);
            }
            synchronized (this.stateLock) {
                this.state = State.IDLE;
            }
            return false;
        }
        int cameraId = this.formatProvider.getCameraId(this.cameraSource);
        String deviceName = this.formatProvider.getDeviceName(cameraId);
        if (cameraId < 0 || deviceName == null) {
            logger.e("Failed to find camera source");
            Listener listener2 = this.listener;
            if (listener2 != null) {
                listener2.onError(2);
            }
            synchronized (this.stateLock) {
                this.state = State.IDLE;
            }
            return false;
        }
        this.webRtcCameraCapturer = new Camera1Capturer(deviceName, this.cameraEventsHandler, false);
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0044  */
    /* JADX WARN: Code duplicated, block: B:24:0x0048  */
    private byte[] alignPicture(Camera.CameraInfo cameraInfo, byte[] bArr) {
        Bitmap bitmapDecodeByteArray;
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                bitmapDecodeByteArray = ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(bArr)));
            } catch (IOException e) {
                e.printStackTrace();
                bitmapDecodeByteArray = null;
            }
        } else {
            bitmapDecodeByteArray = BitmapFactory.decodeByteArray(bArr, 0, bArr.length);
        }
        Bitmap bitmap = bitmapDecodeByteArray;
        if (bitmap != null) {
            int frameOrientation = getFrameOrientation(cameraInfo);
            Matrix matrix = new Matrix();
            if (this.cameraSource == CameraSource.FRONT_CAMERA) {
                if (frameOrientation == 0) {
                    matrix.setScale(-1.0f, 1.0f);
                } else if (frameOrientation == 90) {
                    matrix.setScale(1.0f, -1.0f);
                } else if (frameOrientation == 180) {
                    matrix.setScale(-1.0f, 1.0f);
                } else if (frameOrientation == 270) {
                    matrix.setScale(1.0f, -1.0f);
                }
            }
            matrix.postRotate(frameOrientation);
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmapCreateBitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        }
        logger.e("Failed to align picture data. Returning original image.");
        return bArr;
    }

    private int getFrameOrientation(Camera.CameraInfo cameraInfo) {
        int deviceOrientation = getDeviceOrientation();
        if (cameraInfo.facing == 0) {
            deviceOrientation = 360 - deviceOrientation;
        }
        return (cameraInfo.orientation + deviceOrientation) % 360;
    }

    private int getDeviceOrientation() {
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
    /* JADX INFO: renamed from: updateCameraParametersOnCameraThread, reason: merged with bridge method [inline-methods] */
    public void m109lambda$updateCameraParameters$0$comtwiliovideoCameraCapturer(CameraParameterUpdater cameraParameterUpdater) {
        synchronized (this.stateLock) {
            if (this.state == State.RUNNING) {
                this.camera1Session.checkIsOnCameraThread();
                Camera.Parameters parameters = this.camera1Session.camera.getParameters();
                logger.i("Applying camera parameters");
                cameraParameterUpdater.apply(parameters);
                this.camera1Session.camera.stopPreview();
                this.camera1Session.camera.setPreviewCallbackWithBuffer(null);
                this.camera1Session.camera.setParameters(parameters);
                int iFrameSize = this.camera1Session.captureFormat.frameSize();
                for (int i = 0; i < 3; i++) {
                    this.camera1Session.camera.addCallbackBuffer(ByteBuffer.allocateDirect(iFrameSize).array());
                }
                this.camera1Session.listenForBytebufferFrames();
                this.camera1Session.camera.startPreview();
            } else {
                logger.w("Attempted to update camera parameters while camera capturer is not running");
            }
            this.parameterUpdatePending.set(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: takePictureOnCameraThread, reason: merged with bridge method [inline-methods] */
    public void m107lambda$takePicture$1$comtwiliovideoCameraCapturer(final Handler handler, final PictureListener pictureListener) {
        synchronized (this.stateLock) {
            if (this.state == State.RUNNING) {
                this.camera1Session.checkIsOnCameraThread();
                final Camera.CameraInfo cameraInfo = this.camera1Session.info;
                this.camera1Session.camera.takePicture(new Camera.ShutterCallback() { // from class: com.twilio.video.CameraCapturer$$ExternalSyntheticLambda2
                    @Override // android.hardware.Camera.ShutterCallback
                    public final void onShutter() {
                        CameraCapturer.lambda$takePictureOnCameraThread$2(handler, pictureListener);
                    }
                }, null, new Camera.PictureCallback() { // from class: com.twilio.video.CameraCapturer$$ExternalSyntheticLambda3
                    @Override // android.hardware.Camera.PictureCallback
                    public final void onPictureTaken(byte[] bArr, Camera camera) {
                        this.f$0.m108xf39654ec(cameraInfo, handler, pictureListener, bArr, camera);
                    }
                });
            } else {
                logger.w("Attempted to take picture while capturing is not running");
            }
        }
    }

    static /* synthetic */ void lambda$takePictureOnCameraThread$2(Handler handler, final PictureListener pictureListener) {
        pictureListener.getClass();
        handler.post(new Runnable() { // from class: com.twilio.video.CameraCapturer$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                pictureListener.onShutter();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$takePictureOnCameraThread$4$com-twilio-video-CameraCapturer, reason: not valid java name */
    /* synthetic */ void m108xf39654ec(Camera.CameraInfo cameraInfo, Handler handler, final PictureListener pictureListener, byte[] bArr, Camera camera) {
        final byte[] bArrAlignPicture = alignPicture(cameraInfo, bArr);
        handler.post(new Runnable() { // from class: com.twilio.video.CameraCapturer$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m106lambda$null$3$comtwiliovideoCameraCapturer(pictureListener, bArrAlignPicture);
            }
        });
        synchronized (this.stateLock) {
            if (this.state == State.RUNNING) {
                this.camera1Session.camera.startPreview();
            }
        }
    }

    /* JADX INFO: renamed from: lambda$null$3$com-twilio-video-CameraCapturer, reason: not valid java name */
    /* synthetic */ void m106lambda$null$3$comtwiliovideoCameraCapturer(PictureListener pictureListener, byte[] bArr) {
        pictureListener.onPictureTaken(bArr);
        this.picturePending.set(false);
    }
}
