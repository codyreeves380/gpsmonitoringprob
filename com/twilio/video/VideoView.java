package com.twilio.video;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.ViewGroup;
import tvi.webrtc.RendererCommon;
import tvi.webrtc.SurfaceViewRenderer;

/* JADX INFO: loaded from: classes.dex */
public class VideoView extends SurfaceViewRenderer implements VideoRenderer {
    private static final Logger logger = Logger.getLogger(VideoView.class);
    private EglBaseProvider eglBaseProvider;
    private final RendererCommon.RendererEvents internalEventListener;
    private VideoRenderer.Listener listener;
    private boolean mirror;
    private boolean overlaySurface;
    private final Handler uiThreadHandler;
    private VideoScaleType videoScaleType;

    public VideoView(Context context) {
        this(context, null);
    }

    public VideoView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.uiThreadHandler = new Handler(Looper.getMainLooper());
        this.internalEventListener = new RendererCommon.RendererEvents() { // from class: com.twilio.video.VideoView.1
            @Override // tvi.webrtc.RendererCommon.RendererEvents
            public void onFirstFrameRendered() {
                VideoView.this.refreshRenderer();
                if (VideoView.this.listener != null) {
                    VideoView.this.listener.onFirstFrame();
                }
            }

            @Override // tvi.webrtc.RendererCommon.RendererEvents
            public void onFrameResolutionChanged(int i, int i2, int i3) {
                VideoView.this.refreshRenderer();
                if (VideoView.this.listener != null) {
                    VideoView.this.listener.onFrameDimensionsChanged(i, i2, i3);
                }
            }
        };
        this.mirror = false;
        this.overlaySurface = false;
        this.videoScaleType = VideoScaleType.ASPECT_FIT;
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.VideoView, 0, 0);
        try {
            this.mirror = typedArrayObtainStyledAttributes.getBoolean(R.styleable.VideoView_tviMirror, false);
            this.videoScaleType = VideoScaleType.fromInt(typedArrayObtainStyledAttributes.getInteger(R.styleable.VideoView_tviScaleType, 0));
            this.overlaySurface = typedArrayObtainStyledAttributes.getBoolean(R.styleable.VideoView_tviOverlaySurface, false);
        } finally {
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (isInEditMode()) {
            return;
        }
        this.eglBaseProvider = EglBaseProvider.instance(this);
        setupRenderer();
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onDetachedFromWindow() {
        super.release();
        this.eglBaseProvider.release(this);
        super.onDetachedFromWindow();
    }

    public boolean getMirror() {
        return this.mirror;
    }

    @Override // tvi.webrtc.SurfaceViewRenderer
    public void setMirror(boolean z) {
        this.mirror = z;
        super.setMirror(z);
        refreshRenderer();
    }

    public VideoScaleType getVideoScaleType() {
        return this.videoScaleType;
    }

    public void setVideoScaleType(VideoScaleType videoScaleType) {
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        if (layoutParams != null && (layoutParams.width == -1 || layoutParams.height == -1)) {
            logger.w(String.format("Scale type may not be applied as expected because video view uses MATCH_PARENT. Scaling will be applied as follows: width=%s, height=%s", (layoutParams.width == -1 ? VideoScaleType.ASPECT_FILL : videoScaleType).name(), (layoutParams.height == -1 ? VideoScaleType.ASPECT_FILL : videoScaleType).name()));
        }
        this.videoScaleType = videoScaleType;
        setScalingType(convertToWebRtcScaleType(videoScaleType));
        refreshRenderer();
    }

    public void setListener(VideoRenderer.Listener listener) {
        this.listener = listener;
    }

    @Override // com.twilio.video.VideoRenderer
    public void renderFrame(I420Frame i420Frame) {
        super.renderFrame(i420Frame.webRtcI420Frame);
    }

    public void applyZOrder(boolean z) {
        this.overlaySurface = z;
        setZOrderMediaOverlay(z);
    }

    private void setupRenderer() {
        init(this.eglBaseProvider.getRootEglBase().getEglBaseContext(), this.internalEventListener);
        setMirror(this.mirror);
        setScalingType(convertToWebRtcScaleType(this.videoScaleType));
        setZOrderMediaOverlay(this.overlaySurface);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshRenderer() {
        this.uiThreadHandler.post(new Runnable() { // from class: com.twilio.video.VideoView$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.requestLayout();
            }
        });
    }

    /* JADX INFO: renamed from: com.twilio.video.VideoView$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$com$twilio$video$VideoScaleType;

        static {
            int[] iArr = new int[VideoScaleType.values().length];
            $SwitchMap$com$twilio$video$VideoScaleType = iArr;
            try {
                iArr[VideoScaleType.ASPECT_FIT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$twilio$video$VideoScaleType[VideoScaleType.ASPECT_FILL.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$twilio$video$VideoScaleType[VideoScaleType.ASPECT_BALANCED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private RendererCommon.ScalingType convertToWebRtcScaleType(VideoScaleType videoScaleType) {
        int i = AnonymousClass2.$SwitchMap$com$twilio$video$VideoScaleType[videoScaleType.ordinal()];
        if (i == 1) {
            return RendererCommon.ScalingType.SCALE_ASPECT_FIT;
        }
        if (i == 2) {
            return RendererCommon.ScalingType.SCALE_ASPECT_FILL;
        }
        if (i == 3) {
            return RendererCommon.ScalingType.SCALE_ASPECT_BALANCED;
        }
        return RendererCommon.ScalingType.SCALE_ASPECT_FIT;
    }
}
