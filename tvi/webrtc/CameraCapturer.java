package tvi.webrtc;

import android.content.Context;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import java.util.Arrays;
import javax.annotation.Nullable;

/* JADX INFO: loaded from: classes2.dex */
abstract class CameraCapturer implements CameraVideoCapturer {
    private static final int MAX_OPEN_CAMERA_ATTEMPTS = 3;
    private static final int OPEN_CAMERA_DELAY_MS = 500;
    private static final int OPEN_CAMERA_TIMEOUT = 10000;
    private static final String TAG = "CameraCapturer";
    private Context applicationContext;
    private final CameraEnumerator cameraEnumerator;
    private String cameraName;

    @Nullable
    private CameraVideoCapturer.CameraStatistics cameraStatistics;

    @Nullable
    private Handler cameraThreadHandler;
    private VideoCapturer.CapturerObserver capturerObserver;

    @Nullable
    private CameraSession currentSession;

    @Nullable
    private final CameraVideoCapturer.CameraEventsHandler eventsHandler;
    private boolean firstFrameObserved;
    private int framerate;
    private int height;

    @Nullable
    private CameraVideoCapturer.MediaRecorderHandler mediaRecorderEventsHandler;
    private int openAttemptsRemaining;
    private String pendingCameraName;
    private boolean sessionOpening;

    @Nullable
    private SurfaceTextureHelper surfaceHelper;

    @Nullable
    private CameraVideoCapturer.CameraSwitchHandler switchEventsHandler;
    private final Handler uiThreadHandler;
    private int width;

    @Nullable
    private final CameraSession.CreateSessionCallback createSessionCallback = new CameraSession.CreateSessionCallback() { // from class: tvi.webrtc.CameraCapturer.1
        @Override // tvi.webrtc.CameraSession.CreateSessionCallback
        public void onDone(CameraSession cameraSession) {
            CameraCapturer.this.checkIsOnCameraThread();
            Logging.d(CameraCapturer.TAG, "Create session done. Switch state: " + CameraCapturer.this.switchState + ". MediaRecorder state: " + CameraCapturer.this.mediaRecorderState);
            CameraCapturer.this.uiThreadHandler.removeCallbacks(CameraCapturer.this.openCameraTimeoutRunnable);
            synchronized (CameraCapturer.this.stateLock) {
                CameraCapturer.this.sessionOpening = false;
                CameraCapturer.this.currentSession = cameraSession;
                CameraCapturer.this.capturerObserver.onCapturerStarted(true);
                CameraCapturer cameraCapturer = CameraCapturer.this;
                cameraCapturer.cameraStatistics = new CameraVideoCapturer.CameraStatistics(cameraCapturer.surfaceHelper, CameraCapturer.this.eventsHandler);
                CameraCapturer.this.firstFrameObserved = false;
                CameraCapturer.this.stateLock.notifyAll();
                if (CameraCapturer.this.switchState == SwitchState.IN_PROGRESS) {
                    if (CameraCapturer.this.switchEventsHandler != null) {
                        CameraCapturer.this.switchEventsHandler.onCameraSwitchDone(CameraCapturer.this.cameraEnumerator.isFrontFacing(CameraCapturer.this.cameraName));
                        CameraCapturer.this.switchEventsHandler = null;
                    }
                    CameraCapturer.this.switchState = SwitchState.IDLE;
                } else if (CameraCapturer.this.switchState == SwitchState.PENDING) {
                    CameraCapturer.this.switchState = SwitchState.IDLE;
                    CameraCapturer cameraCapturer2 = CameraCapturer.this;
                    cameraCapturer2.switchCameraInternal(cameraCapturer2.switchEventsHandler);
                }
                if (CameraCapturer.this.mediaRecorderState == MediaRecorderState.IDLE_TO_ACTIVE || CameraCapturer.this.mediaRecorderState == MediaRecorderState.ACTIVE_TO_IDLE) {
                    if (CameraCapturer.this.mediaRecorderEventsHandler != null) {
                        CameraCapturer.this.mediaRecorderEventsHandler.onMediaRecorderSuccess();
                        CameraCapturer.this.mediaRecorderEventsHandler = null;
                    }
                    if (CameraCapturer.this.mediaRecorderState == MediaRecorderState.IDLE_TO_ACTIVE) {
                        CameraCapturer.this.mediaRecorderState = MediaRecorderState.ACTIVE;
                    } else {
                        CameraCapturer.this.mediaRecorderState = MediaRecorderState.IDLE;
                    }
                }
            }
        }

        @Override // tvi.webrtc.CameraSession.CreateSessionCallback
        public void onFailure(CameraSession.FailureType failureType, String str) {
            CameraCapturer.this.checkIsOnCameraThread();
            CameraCapturer.this.uiThreadHandler.removeCallbacks(CameraCapturer.this.openCameraTimeoutRunnable);
            synchronized (CameraCapturer.this.stateLock) {
                CameraCapturer.this.capturerObserver.onCapturerStarted(false);
                CameraCapturer.access$1810(CameraCapturer.this);
                if (CameraCapturer.this.openAttemptsRemaining <= 0) {
                    Logging.w(CameraCapturer.TAG, "Opening camera failed, passing: " + str);
                    CameraCapturer.this.sessionOpening = false;
                    CameraCapturer.this.stateLock.notifyAll();
                    if (CameraCapturer.this.switchState != SwitchState.IDLE) {
                        if (CameraCapturer.this.switchEventsHandler != null) {
                            CameraCapturer.this.switchEventsHandler.onCameraSwitchError(str);
                            CameraCapturer.this.switchEventsHandler = null;
                        }
                        CameraCapturer.this.switchState = SwitchState.IDLE;
                    }
                    if (CameraCapturer.this.mediaRecorderState != MediaRecorderState.IDLE) {
                        if (CameraCapturer.this.mediaRecorderEventsHandler != null) {
                            CameraCapturer.this.mediaRecorderEventsHandler.onMediaRecorderError(str);
                            CameraCapturer.this.mediaRecorderEventsHandler = null;
                        }
                        CameraCapturer.this.mediaRecorderState = MediaRecorderState.IDLE;
                    }
                    if (failureType == CameraSession.FailureType.DISCONNECTED) {
                        CameraCapturer.this.eventsHandler.onCameraDisconnected();
                    } else {
                        CameraCapturer.this.eventsHandler.onCameraError(str);
                    }
                } else {
                    Logging.w(CameraCapturer.TAG, "Opening camera failed, retry: " + str);
                    CameraCapturer.this.createSessionInternal(500, null);
                }
            }
        }
    };

    @Nullable
    private final CameraSession.Events cameraSessionEventsHandler = new CameraSession.Events() { // from class: tvi.webrtc.CameraCapturer.2
        @Override // tvi.webrtc.CameraSession.Events
        public void onCameraOpening() {
            CameraCapturer.this.checkIsOnCameraThread();
            synchronized (CameraCapturer.this.stateLock) {
                if (CameraCapturer.this.currentSession == null) {
                    CameraCapturer.this.eventsHandler.onCameraOpening(CameraCapturer.this.cameraName);
                } else {
                    Logging.w(CameraCapturer.TAG, "onCameraOpening while session was open.");
                }
            }
        }

        @Override // tvi.webrtc.CameraSession.Events
        public void onCameraError(CameraSession cameraSession, String str) {
            CameraCapturer.this.checkIsOnCameraThread();
            synchronized (CameraCapturer.this.stateLock) {
                if (cameraSession == CameraCapturer.this.currentSession) {
                    CameraCapturer.this.eventsHandler.onCameraError(str);
                    CameraCapturer.this.stopCapture();
                } else {
                    Logging.w(CameraCapturer.TAG, "onCameraError from another session: " + str);
                }
            }
        }

        @Override // tvi.webrtc.CameraSession.Events
        public void onCameraDisconnected(CameraSession cameraSession) {
            CameraCapturer.this.checkIsOnCameraThread();
            synchronized (CameraCapturer.this.stateLock) {
                if (cameraSession == CameraCapturer.this.currentSession) {
                    CameraCapturer.this.eventsHandler.onCameraDisconnected();
                    CameraCapturer.this.stopCapture();
                } else {
                    Logging.w(CameraCapturer.TAG, "onCameraDisconnected from another session.");
                }
            }
        }

        @Override // tvi.webrtc.CameraSession.Events
        public void onCameraClosed(CameraSession cameraSession) {
            CameraCapturer.this.checkIsOnCameraThread();
            synchronized (CameraCapturer.this.stateLock) {
                if (cameraSession == CameraCapturer.this.currentSession || CameraCapturer.this.currentSession == null) {
                    CameraCapturer.this.eventsHandler.onCameraClosed();
                } else {
                    Logging.d(CameraCapturer.TAG, "onCameraClosed from another session.");
                }
            }
        }

        @Override // tvi.webrtc.CameraSession.Events
        public void onFrameCaptured(CameraSession cameraSession, VideoFrame videoFrame) {
            CameraCapturer.this.checkIsOnCameraThread();
            synchronized (CameraCapturer.this.stateLock) {
                if (cameraSession == CameraCapturer.this.currentSession) {
                    if (!CameraCapturer.this.firstFrameObserved) {
                        CameraCapturer.this.eventsHandler.onFirstFrameAvailable();
                        CameraCapturer.this.firstFrameObserved = true;
                    }
                    CameraCapturer.this.cameraStatistics.addFrame();
                    CameraCapturer.this.capturerObserver.onFrameCaptured(videoFrame);
                    return;
                }
                Logging.w(CameraCapturer.TAG, "onTextureFrameCaptured from another session.");
            }
        }
    };
    private final Runnable openCameraTimeoutRunnable = new Runnable() { // from class: tvi.webrtc.CameraCapturer.3
        @Override // java.lang.Runnable
        public void run() {
            CameraCapturer.this.eventsHandler.onCameraError("Camera failed to start within timeout.");
        }
    };
    private final Object stateLock = new Object();
    private SwitchState switchState = SwitchState.IDLE;
    private MediaRecorderState mediaRecorderState = MediaRecorderState.IDLE;

    enum MediaRecorderState {
        IDLE,
        IDLE_TO_ACTIVE,
        ACTIVE_TO_IDLE,
        ACTIVE
    }

    enum SwitchState {
        IDLE,
        PENDING,
        IN_PROGRESS
    }

    protected abstract void createCameraSession(CameraSession.CreateSessionCallback createSessionCallback, CameraSession.Events events, Context context, SurfaceTextureHelper surfaceTextureHelper, MediaRecorder mediaRecorder, String str, int i, int i2, int i3);

    @Override // tvi.webrtc.VideoCapturer
    public boolean isScreencast() {
        return false;
    }

    static /* synthetic */ int access$1810(CameraCapturer cameraCapturer) {
        int i = cameraCapturer.openAttemptsRemaining;
        cameraCapturer.openAttemptsRemaining = i - 1;
        return i;
    }

    public CameraCapturer(String str, @Nullable CameraVideoCapturer.CameraEventsHandler cameraEventsHandler, CameraEnumerator cameraEnumerator) {
        this.eventsHandler = cameraEventsHandler == null ? new CameraVideoCapturer.CameraEventsHandler() { // from class: tvi.webrtc.CameraCapturer.4
            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraClosed() {
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraDisconnected() {
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraError(String str2) {
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraFreezed(String str2) {
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onCameraOpening(String str2) {
            }

            @Override // tvi.webrtc.CameraVideoCapturer.CameraEventsHandler
            public void onFirstFrameAvailable() {
            }
        } : cameraEventsHandler;
        this.cameraEnumerator = cameraEnumerator;
        this.cameraName = str;
        this.uiThreadHandler = new Handler(Looper.getMainLooper());
        String[] deviceNames = cameraEnumerator.getDeviceNames();
        if (deviceNames.length == 0) {
            throw new RuntimeException("No cameras attached.");
        }
        if (Arrays.asList(deviceNames).contains(this.cameraName)) {
            return;
        }
        throw new IllegalArgumentException("Camera name " + this.cameraName + " does not match any known camera device.");
    }

    @Override // tvi.webrtc.VideoCapturer
    public void initialize(@Nullable SurfaceTextureHelper surfaceTextureHelper, Context context, VideoCapturer.CapturerObserver capturerObserver) {
        this.applicationContext = context;
        this.capturerObserver = capturerObserver;
        this.surfaceHelper = surfaceTextureHelper;
        this.cameraThreadHandler = surfaceTextureHelper == null ? null : surfaceTextureHelper.getHandler();
    }

    @Override // tvi.webrtc.VideoCapturer
    public void startCapture(int i, int i2, int i3) {
        Logging.d(TAG, "startCapture: " + i + "x" + i2 + "@" + i3);
        if (this.applicationContext == null) {
            throw new RuntimeException("CameraCapturer must be initialized before calling startCapture.");
        }
        synchronized (this.stateLock) {
            if (!this.sessionOpening && this.currentSession == null) {
                this.width = i;
                this.height = i2;
                this.framerate = i3;
                this.sessionOpening = true;
                this.openAttemptsRemaining = 3;
                createSessionInternal(0, null);
                return;
            }
            Logging.w(TAG, "Session already open");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createSessionInternal(int i, final MediaRecorder mediaRecorder) {
        this.uiThreadHandler.postDelayed(this.openCameraTimeoutRunnable, i + OPEN_CAMERA_TIMEOUT);
        this.cameraThreadHandler.postDelayed(new Runnable() { // from class: tvi.webrtc.CameraCapturer.5
            @Override // java.lang.Runnable
            public void run() {
                CameraCapturer cameraCapturer = CameraCapturer.this;
                cameraCapturer.createCameraSession(cameraCapturer.createSessionCallback, CameraCapturer.this.cameraSessionEventsHandler, CameraCapturer.this.applicationContext, CameraCapturer.this.surfaceHelper, mediaRecorder, CameraCapturer.this.cameraName, CameraCapturer.this.width, CameraCapturer.this.height, CameraCapturer.this.framerate);
            }
        }, i);
    }

    @Override // tvi.webrtc.VideoCapturer
    public void stopCapture() {
        Logging.d(TAG, "Stop capture");
        synchronized (this.stateLock) {
            while (this.sessionOpening) {
                Logging.d(TAG, "Stop capture: Waiting for session to open");
                try {
                    this.stateLock.wait();
                } catch (InterruptedException unused) {
                    Logging.w(TAG, "Stop capture interrupted while waiting for the session to open.");
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            if (this.currentSession != null) {
                Logging.d(TAG, "Stop capture: Nulling session");
                this.cameraStatistics.release();
                this.cameraStatistics = null;
                final CameraSession cameraSession = this.currentSession;
                this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.6
                    @Override // java.lang.Runnable
                    public void run() {
                        cameraSession.stop();
                    }
                });
                this.currentSession = null;
                this.capturerObserver.onCapturerStopped();
            } else {
                Logging.d(TAG, "Stop capture: No session open");
            }
        }
        Logging.d(TAG, "Stop capture done");
    }

    @Override // tvi.webrtc.VideoCapturer
    public void changeCaptureFormat(int i, int i2, int i3) {
        Logging.d(TAG, "changeCaptureFormat: " + i + "x" + i2 + "@" + i3);
        synchronized (this.stateLock) {
            stopCapture();
            startCapture(i, i2, i3);
        }
    }

    @Override // tvi.webrtc.VideoCapturer
    public void dispose() {
        Logging.d(TAG, "dispose");
        stopCapture();
    }

    @Override // tvi.webrtc.CameraVideoCapturer
    public void switchCamera(final CameraVideoCapturer.CameraSwitchHandler cameraSwitchHandler) {
        Logging.d(TAG, "switchCamera");
        this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.7
            @Override // java.lang.Runnable
            public void run() {
                String[] deviceNames = CameraCapturer.this.cameraEnumerator.getDeviceNames();
                int iIndexOf = Arrays.asList(deviceNames).indexOf(CameraCapturer.this.cameraName);
                CameraCapturer.this.pendingCameraName = deviceNames[(iIndexOf + 1) % deviceNames.length];
                CameraCapturer.this.switchCameraInternal(cameraSwitchHandler);
            }
        });
    }

    public void switchCamera(final String str, final CameraVideoCapturer.CameraSwitchHandler cameraSwitchHandler) {
        Logging.d(TAG, "switchCamera");
        this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.8
            @Override // java.lang.Runnable
            public void run() {
                CameraCapturer.this.pendingCameraName = str;
                CameraCapturer.this.switchCameraInternal(cameraSwitchHandler);
            }
        });
    }

    @Override // tvi.webrtc.CameraVideoCapturer
    public void addMediaRecorderToCamera(final MediaRecorder mediaRecorder, final CameraVideoCapturer.MediaRecorderHandler mediaRecorderHandler) {
        Logging.d(TAG, "addMediaRecorderToCamera");
        this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.9
            @Override // java.lang.Runnable
            public void run() {
                CameraCapturer.this.updateMediaRecorderInternal(mediaRecorder, mediaRecorderHandler);
            }
        });
    }

    @Override // tvi.webrtc.CameraVideoCapturer
    public void removeMediaRecorderFromCamera(final CameraVideoCapturer.MediaRecorderHandler mediaRecorderHandler) {
        Logging.d(TAG, "removeMediaRecorderFromCamera");
        this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.10
            @Override // java.lang.Runnable
            public void run() {
                CameraCapturer.this.updateMediaRecorderInternal(null, mediaRecorderHandler);
            }
        });
    }

    public void printStackTrace() {
        Handler handler = this.cameraThreadHandler;
        Thread thread = handler != null ? handler.getLooper().getThread() : null;
        if (thread != null) {
            StackTraceElement[] stackTrace = thread.getStackTrace();
            if (stackTrace.length > 0) {
                Logging.d(TAG, "CameraCapturer stack trace:");
                for (StackTraceElement stackTraceElement : stackTrace) {
                    Logging.d(TAG, stackTraceElement.toString());
                }
            }
        }
    }

    @Nullable
    public CameraSession getCameraSession() {
        CameraSession cameraSession;
        synchronized (this.stateLock) {
            cameraSession = this.currentSession;
        }
        return cameraSession;
    }

    private void reportCameraSwitchError(String str, @Nullable CameraVideoCapturer.CameraSwitchHandler cameraSwitchHandler) {
        Logging.e(TAG, str);
        if (cameraSwitchHandler != null) {
            cameraSwitchHandler.onCameraSwitchError(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchCameraInternal(@Nullable CameraVideoCapturer.CameraSwitchHandler cameraSwitchHandler) {
        checkIsOnCameraThread();
        Logging.d(TAG, "switchCamera internal");
        if (this.cameraEnumerator.getDeviceNames().length < 2) {
            if (cameraSwitchHandler != null) {
                cameraSwitchHandler.onCameraSwitchError("No camera to switch to.");
                return;
            }
            return;
        }
        synchronized (this.stateLock) {
            if (this.switchState != SwitchState.IDLE) {
                reportCameraSwitchError("Camera switch already in progress.", cameraSwitchHandler);
                return;
            }
            if (this.mediaRecorderState != MediaRecorderState.IDLE) {
                reportCameraSwitchError("switchCamera: media recording is active", cameraSwitchHandler);
                return;
            }
            boolean z = this.sessionOpening;
            if (!z && this.currentSession == null) {
                reportCameraSwitchError("switchCamera: camera is not running.", cameraSwitchHandler);
                return;
            }
            this.switchEventsHandler = cameraSwitchHandler;
            if (z) {
                this.switchState = SwitchState.PENDING;
                return;
            }
            this.switchState = SwitchState.IN_PROGRESS;
            Logging.d(TAG, "switchCamera: Stopping session");
            this.cameraStatistics.release();
            this.cameraStatistics = null;
            final CameraSession cameraSession = this.currentSession;
            this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.11
                @Override // java.lang.Runnable
                public void run() {
                    cameraSession.stop();
                }
            });
            this.currentSession = null;
            this.cameraName = this.pendingCameraName;
            this.sessionOpening = true;
            this.openAttemptsRemaining = 1;
            createSessionInternal(0, null);
            Logging.d(TAG, "switchCamera done");
        }
    }

    private void reportUpdateMediaRecorderError(String str, @Nullable CameraVideoCapturer.MediaRecorderHandler mediaRecorderHandler) {
        checkIsOnCameraThread();
        Logging.e(TAG, str);
        if (mediaRecorderHandler != null) {
            mediaRecorderHandler.onMediaRecorderError(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:22:0x0054 A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    /* JADX WARN: Code duplicated, block: B:25:0x005b A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    /* JADX WARN: Code duplicated, block: B:27:0x005f A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    /* JADX WARN: Code duplicated, block: B:30:0x0066 A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    /* JADX WARN: Code duplicated, block: B:32:0x006a A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    /* JADX WARN: Code duplicated, block: B:35:0x0071 A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    /* JADX WARN: Code duplicated, block: B:37:0x0075 A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    /* JADX WARN: Code duplicated, block: B:38:0x0078 A[Catch: all -> 0x003d, TryCatch #0 {all -> 0x003d, blocks: (B:9:0x0036, B:17:0x0047, B:18:0x004c, B:15:0x0041, B:20:0x004e, B:22:0x0054, B:23:0x0059, B:25:0x005b, B:27:0x005f, B:28:0x0064, B:30:0x0066, B:32:0x006a, B:33:0x006f, B:35:0x0071, B:37:0x0075, B:39:0x007a, B:40:0x00a0, B:38:0x0078), top: B:45:0x0036 }] */
    public void updateMediaRecorderInternal(@Nullable MediaRecorder mediaRecorder, CameraVideoCapturer.MediaRecorderHandler mediaRecorderHandler) {
        MediaRecorderState mediaRecorderState;
        checkIsOnCameraThread();
        boolean z = mediaRecorder != null;
        Logging.d(TAG, "updateMediaRecoderInternal internal. State: " + this.mediaRecorderState + ". Switch state: " + this.switchState + ". Add MediaRecorder: " + z);
        synchronized (this.stateLock) {
            if (z) {
                try {
                    if (this.mediaRecorderState == MediaRecorderState.IDLE) {
                        if (!z || this.mediaRecorderState == MediaRecorderState.ACTIVE) {
                            if (this.switchState != SwitchState.IDLE) {
                                reportUpdateMediaRecorderError("MediaRecorder update while camera is switching.", mediaRecorderHandler);
                                return;
                            }
                            if (this.currentSession == null) {
                                reportUpdateMediaRecorderError("MediaRecorder update while camera is closed.", mediaRecorderHandler);
                                return;
                            }
                            if (this.sessionOpening) {
                                reportUpdateMediaRecorderError("MediaRecorder update while camera is still opening.", mediaRecorderHandler);
                                return;
                            }
                            this.mediaRecorderEventsHandler = mediaRecorderHandler;
                            if (z) {
                                mediaRecorderState = MediaRecorderState.IDLE_TO_ACTIVE;
                            } else {
                                mediaRecorderState = MediaRecorderState.ACTIVE_TO_IDLE;
                            }
                            this.mediaRecorderState = mediaRecorderState;
                            Logging.d(TAG, "updateMediaRecoder: Stopping session");
                            this.cameraStatistics.release();
                            this.cameraStatistics = null;
                            final CameraSession cameraSession = this.currentSession;
                            this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.12
                                @Override // java.lang.Runnable
                                public void run() {
                                    cameraSession.stop();
                                }
                            });
                            this.currentSession = null;
                            this.sessionOpening = true;
                            this.openAttemptsRemaining = 1;
                            createSessionInternal(0, mediaRecorder);
                            Logging.d(TAG, "updateMediaRecoderInternal done");
                            return;
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            } else {
                if (!z) {
                }
                if (this.switchState != SwitchState.IDLE) {
                    reportUpdateMediaRecorderError("MediaRecorder update while camera is switching.", mediaRecorderHandler);
                    return;
                }
                if (this.currentSession == null) {
                    reportUpdateMediaRecorderError("MediaRecorder update while camera is closed.", mediaRecorderHandler);
                    return;
                }
                if (this.sessionOpening) {
                    reportUpdateMediaRecorderError("MediaRecorder update while camera is still opening.", mediaRecorderHandler);
                    return;
                }
                this.mediaRecorderEventsHandler = mediaRecorderHandler;
                if (z) {
                    mediaRecorderState = MediaRecorderState.IDLE_TO_ACTIVE;
                } else {
                    mediaRecorderState = MediaRecorderState.ACTIVE_TO_IDLE;
                }
                this.mediaRecorderState = mediaRecorderState;
                Logging.d(TAG, "updateMediaRecoder: Stopping session");
                this.cameraStatistics.release();
                this.cameraStatistics = null;
                final CameraSession cameraSession2 = this.currentSession;
                this.cameraThreadHandler.post(new Runnable() { // from class: tvi.webrtc.CameraCapturer.12
                    @Override // java.lang.Runnable
                    public void run() {
                        cameraSession2.stop();
                    }
                });
                this.currentSession = null;
                this.sessionOpening = true;
                this.openAttemptsRemaining = 1;
                createSessionInternal(0, mediaRecorder);
                Logging.d(TAG, "updateMediaRecoderInternal done");
                return;
            }
            reportUpdateMediaRecorderError("Incorrect state for MediaRecorder update.", mediaRecorderHandler);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkIsOnCameraThread() {
        if (Thread.currentThread() == this.cameraThreadHandler.getLooper().getThread()) {
            return;
        }
        Logging.e(TAG, "Check is on camera thread failed.");
        throw new RuntimeException("Not on camera thread.");
    }

    protected String getCameraName() {
        String str;
        synchronized (this.stateLock) {
            str = this.cameraName;
        }
        return str;
    }
}
