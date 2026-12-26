package tvi.webrtc;

import android.graphics.Matrix;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaCrypto;
import android.media.MediaFormat;
import android.opengl.GLES20;
import android.os.Build;
import android.os.Bundle;
import android.view.Surface;
import com.google.android.gms.common.Scopes;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import kotlin.UByte;

/* JADX INFO: loaded from: classes2.dex */
@JNINamespace("webrtc::jni")
public class MediaCodecVideoEncoder {
    private static final int BITRATE_ADJUSTMENT_FPS = 30;
    private static final double BITRATE_CORRECTION_MAX_SCALE = 4.0d;
    private static final double BITRATE_CORRECTION_SEC = 3.0d;
    private static final int BITRATE_CORRECTION_STEPS = 20;
    private static final int COLOR_QCOM_FORMATYUV420PackedSemiPlanar32m = 2141391876;
    private static final int DEQUEUE_TIMEOUT = 0;
    private static final String[] H264_HW_EXCEPTION_MODELS;
    private static final String H264_MIME_TYPE = "video/avc";
    private static final int MAXIMUM_INITIAL_FPS = 30;
    private static final int MEDIA_CODEC_RELEASE_TIMEOUT_MS = 5000;
    private static final long QCOM_VP8_KEY_FRAME_INTERVAL_ANDROID_L_MS = 15000;
    private static final long QCOM_VP8_KEY_FRAME_INTERVAL_ANDROID_M_MS = 20000;
    private static final long QCOM_VP8_KEY_FRAME_INTERVAL_ANDROID_N_MS = 15000;
    private static final String TAG = "MediaCodecVideoEncoder";
    private static final int VIDEO_AVCLevel3 = 256;
    private static final int VIDEO_AVCProfileHigh = 8;
    private static final int VIDEO_ControlRateConstant = 2;
    private static final String VP8_MIME_TYPE = "video/x-vnd.on2.vp8";
    private static final String VP9_MIME_TYPE = "video/x-vnd.on2.vp9";
    private static int codecErrors;

    @Nullable
    private static MediaCodecVideoEncoderErrorCallback errorCallback;
    private static final MediaCodecProperties exynosH264HighProfileHwProperties;
    private static final MediaCodecProperties exynosH264HwProperties;
    private static final MediaCodecProperties exynosVp9HwProperties;
    private static final MediaCodecProperties[] h264HighProfileHwList;
    private static final MediaCodecProperties mediatekH264HwProperties;
    private static final MediaCodecProperties qcomH264HwProperties;
    private static final MediaCodecProperties qcomVp9HwProperties;

    @Nullable
    private static MediaCodecVideoEncoder runningInstance;
    private static final int[] supportedColorList;
    private static final int[] supportedSurfaceColorList;
    private static final MediaCodecProperties[] vp9HwList;
    private double bitrateAccumulator;
    private double bitrateAccumulatorMax;
    private int bitrateAdjustmentScaleExp;
    private double bitrateObservationTimeMs;
    private int colorFormat;

    @Nullable
    private GlRectDrawer drawer;

    @Nullable
    private EglBase14 eglBase;
    private long forcedKeyFrameMs;
    private int height;

    @Nullable
    private Surface inputSurface;
    private long lastKeyFrameMs;

    @Nullable
    private MediaCodec mediaCodec;

    @Nullable
    private Thread mediaCodecThread;
    private ByteBuffer[] outputBuffers;
    private int profile;
    private int targetBitrateBps;
    private int targetFps;
    private VideoCodecType type;
    private int width;
    private static Set<String> hwEncoderDisabledTypes = new HashSet();
    private static final MediaCodecProperties qcomVp8HwProperties = new MediaCodecProperties("OMX.qcom.", 19, BitrateAdjustmentType.NO_ADJUSTMENT);
    private static final MediaCodecProperties exynosVp8HwProperties = new MediaCodecProperties("OMX.Exynos.", 23, BitrateAdjustmentType.DYNAMIC_ADJUSTMENT);
    private static final MediaCodecProperties intelVp8HwProperties = new MediaCodecProperties("OMX.Intel.", 21, BitrateAdjustmentType.NO_ADJUSTMENT);
    private BitrateAdjustmentType bitrateAdjustmentType = BitrateAdjustmentType.NO_ADJUSTMENT;

    @Nullable
    private ByteBuffer configData = null;

    public enum BitrateAdjustmentType {
        NO_ADJUSTMENT,
        FRAMERATE_ADJUSTMENT,
        DYNAMIC_ADJUSTMENT
    }

    public interface MediaCodecVideoEncoderErrorCallback {
        void onMediaCodecVideoEncoderCriticalError(int i);
    }

    private static native void nativeFillInputBuffer(long j, int i, ByteBuffer byteBuffer, int i2, ByteBuffer byteBuffer2, int i3, ByteBuffer byteBuffer3, int i4);

    public enum VideoCodecType {
        VIDEO_CODEC_VP8,
        VIDEO_CODEC_VP9,
        VIDEO_CODEC_H264;

        static VideoCodecType fromNativeIndex(int i) {
            return values()[i];
        }
    }

    static {
        MediaCodecProperties mediaCodecProperties = new MediaCodecProperties("OMX.qcom.", 24, BitrateAdjustmentType.NO_ADJUSTMENT);
        qcomVp9HwProperties = mediaCodecProperties;
        MediaCodecProperties mediaCodecProperties2 = new MediaCodecProperties("OMX.Exynos.", 24, BitrateAdjustmentType.FRAMERATE_ADJUSTMENT);
        exynosVp9HwProperties = mediaCodecProperties2;
        vp9HwList = new MediaCodecProperties[]{mediaCodecProperties, mediaCodecProperties2};
        qcomH264HwProperties = new MediaCodecProperties("OMX.qcom.", 19, BitrateAdjustmentType.NO_ADJUSTMENT);
        exynosH264HwProperties = new MediaCodecProperties("OMX.Exynos.", 21, BitrateAdjustmentType.FRAMERATE_ADJUSTMENT);
        mediatekH264HwProperties = new MediaCodecProperties("OMX.MTK.", 27, BitrateAdjustmentType.FRAMERATE_ADJUSTMENT);
        MediaCodecProperties mediaCodecProperties3 = new MediaCodecProperties("OMX.Exynos.", 23, BitrateAdjustmentType.FRAMERATE_ADJUSTMENT);
        exynosH264HighProfileHwProperties = mediaCodecProperties3;
        h264HighProfileHwList = new MediaCodecProperties[]{mediaCodecProperties3};
        H264_HW_EXCEPTION_MODELS = new String[]{"SAMSUNG-SGH-I337", "Nexus 7", "Nexus 4"};
        supportedColorList = new int[]{19, 21, 2141391872, COLOR_QCOM_FORMATYUV420PackedSemiPlanar32m};
        supportedSurfaceColorList = new int[]{2130708361};
    }

    public enum H264Profile {
        CONSTRAINED_BASELINE(0),
        BASELINE(1),
        MAIN(2),
        CONSTRAINED_HIGH(3),
        HIGH(4);

        private final int value;

        H264Profile(int i) {
            this.value = i;
        }

        public int getValue() {
            return this.value;
        }
    }

    private static class MediaCodecProperties {
        public final BitrateAdjustmentType bitrateAdjustmentType;
        public final String codecPrefix;
        public final int minSdk;

        MediaCodecProperties(String str, int i, BitrateAdjustmentType bitrateAdjustmentType) {
            this.codecPrefix = str;
            this.minSdk = i;
            this.bitrateAdjustmentType = bitrateAdjustmentType;
        }
    }

    private static MediaCodecProperties[] vp8HwList() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(qcomVp8HwProperties);
        arrayList.add(exynosVp8HwProperties);
        if (PeerConnectionFactory.fieldTrialsFindFullName("WebRTC-IntelVP8").equals(PeerConnectionFactory.TRIAL_ENABLED)) {
            arrayList.add(intelVp8HwProperties);
        }
        return (MediaCodecProperties[]) arrayList.toArray(new MediaCodecProperties[arrayList.size()]);
    }

    private static final MediaCodecProperties[] h264HwList() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(qcomH264HwProperties);
        arrayList.add(exynosH264HwProperties);
        if (PeerConnectionFactory.fieldTrialsFindFullName("WebRTC-MediaTekH264").equals(PeerConnectionFactory.TRIAL_ENABLED)) {
            arrayList.add(mediatekH264HwProperties);
        }
        return (MediaCodecProperties[]) arrayList.toArray(new MediaCodecProperties[arrayList.size()]);
    }

    public static void setErrorCallback(MediaCodecVideoEncoderErrorCallback mediaCodecVideoEncoderErrorCallback) {
        Logging.d(TAG, "Set error callback");
        errorCallback = mediaCodecVideoEncoderErrorCallback;
    }

    public static void disableVp8HwCodec() {
        Logging.w(TAG, "VP8 encoding is disabled by application.");
        hwEncoderDisabledTypes.add(VP8_MIME_TYPE);
    }

    public static void disableVp9HwCodec() {
        Logging.w(TAG, "VP9 encoding is disabled by application.");
        hwEncoderDisabledTypes.add(VP9_MIME_TYPE);
    }

    public static void disableH264HwCodec() {
        Logging.w(TAG, "H.264 encoding is disabled by application.");
        hwEncoderDisabledTypes.add(H264_MIME_TYPE);
    }

    public static boolean isVp8HwSupported() {
        return (hwEncoderDisabledTypes.contains(VP8_MIME_TYPE) || findHwEncoder(VP8_MIME_TYPE, vp8HwList(), supportedColorList) == null) ? false : true;
    }

    @Nullable
    public static EncoderProperties vp8HwEncoderProperties() {
        if (hwEncoderDisabledTypes.contains(VP8_MIME_TYPE)) {
            return null;
        }
        return findHwEncoder(VP8_MIME_TYPE, vp8HwList(), supportedColorList);
    }

    public static boolean isVp9HwSupported() {
        return (hwEncoderDisabledTypes.contains(VP9_MIME_TYPE) || findHwEncoder(VP9_MIME_TYPE, vp9HwList, supportedColorList) == null) ? false : true;
    }

    public static boolean isH264HwSupported() {
        return (hwEncoderDisabledTypes.contains(H264_MIME_TYPE) || findHwEncoder(H264_MIME_TYPE, h264HwList(), supportedColorList) == null) ? false : true;
    }

    public static boolean isH264HighProfileHwSupported() {
        return (hwEncoderDisabledTypes.contains(H264_MIME_TYPE) || findHwEncoder(H264_MIME_TYPE, h264HighProfileHwList, supportedColorList) == null) ? false : true;
    }

    public static boolean isVp8HwSupportedUsingTextures() {
        return (hwEncoderDisabledTypes.contains(VP8_MIME_TYPE) || findHwEncoder(VP8_MIME_TYPE, vp8HwList(), supportedSurfaceColorList) == null) ? false : true;
    }

    public static boolean isVp9HwSupportedUsingTextures() {
        return (hwEncoderDisabledTypes.contains(VP9_MIME_TYPE) || findHwEncoder(VP9_MIME_TYPE, vp9HwList, supportedSurfaceColorList) == null) ? false : true;
    }

    public static boolean isH264HwSupportedUsingTextures() {
        return (hwEncoderDisabledTypes.contains(H264_MIME_TYPE) || findHwEncoder(H264_MIME_TYPE, h264HwList(), supportedSurfaceColorList) == null) ? false : true;
    }

    public static class EncoderProperties {
        public final BitrateAdjustmentType bitrateAdjustmentType;
        public final String codecName;
        public final int colorFormat;

        public EncoderProperties(String str, int i, BitrateAdjustmentType bitrateAdjustmentType) {
            this.codecName = str;
            this.colorFormat = i;
            this.bitrateAdjustmentType = bitrateAdjustmentType;
        }
    }

    @Nullable
    private static EncoderProperties findHwEncoder(String str, MediaCodecProperties[] mediaCodecPropertiesArr, int[] iArr) {
        MediaCodecInfo codecInfoAt;
        String name;
        boolean z;
        if (str.equals(H264_MIME_TYPE) && Arrays.asList(H264_HW_EXCEPTION_MODELS).contains(Build.MODEL)) {
            Logging.w(TAG, "Model: " + Build.MODEL + " has black listed H.264 encoder.");
            return null;
        }
        for (int i = 0; i < MediaCodecList.getCodecCount(); i++) {
            try {
                codecInfoAt = MediaCodecList.getCodecInfoAt(i);
            } catch (IllegalArgumentException e) {
                Logging.e(TAG, "Cannot retrieve encoder codec info", e);
                codecInfoAt = null;
            }
            if (codecInfoAt != null && codecInfoAt.isEncoder()) {
                String[] supportedTypes = codecInfoAt.getSupportedTypes();
                int length = supportedTypes.length;
                int i2 = 0;
                while (true) {
                    if (i2 >= length) {
                        name = null;
                        break;
                    }
                    if (supportedTypes[i2].equals(str)) {
                        name = codecInfoAt.getName();
                        break;
                    }
                    i2++;
                }
                if (name == null) {
                    continue;
                } else {
                    Logging.v(TAG, "Found candidate encoder " + name);
                    BitrateAdjustmentType bitrateAdjustmentType = BitrateAdjustmentType.NO_ADJUSTMENT;
                    int length2 = mediaCodecPropertiesArr.length;
                    int i3 = 0;
                    while (true) {
                        if (i3 >= length2) {
                            z = false;
                            break;
                        }
                        MediaCodecProperties mediaCodecProperties = mediaCodecPropertiesArr[i3];
                        if (name.startsWith(mediaCodecProperties.codecPrefix)) {
                            if (Build.VERSION.SDK_INT >= mediaCodecProperties.minSdk) {
                                if (mediaCodecProperties.bitrateAdjustmentType != BitrateAdjustmentType.NO_ADJUSTMENT) {
                                    bitrateAdjustmentType = mediaCodecProperties.bitrateAdjustmentType;
                                    Logging.w(TAG, "Codec " + name + " requires bitrate adjustment: " + bitrateAdjustmentType);
                                }
                                z = true;
                                break;
                            }
                            Logging.w(TAG, "Codec " + name + " is disabled due to SDK version " + Build.VERSION.SDK_INT);
                        }
                        i3++;
                    }
                    if (z) {
                        try {
                            MediaCodecInfo.CodecCapabilities capabilitiesForType = codecInfoAt.getCapabilitiesForType(str);
                            for (int i4 : capabilitiesForType.colorFormats) {
                                Logging.v(TAG, "   Color: 0x" + Integer.toHexString(i4));
                            }
                            for (int i5 : iArr) {
                                for (int i6 : capabilitiesForType.colorFormats) {
                                    if (i6 == i5) {
                                        Logging.d(TAG, "Found target encoder for mime " + str + " : " + name + ". Color: 0x" + Integer.toHexString(i6) + ". Bitrate adjustment: " + bitrateAdjustmentType);
                                        return new EncoderProperties(name, i6, bitrateAdjustmentType);
                                    }
                                }
                            }
                        } catch (IllegalArgumentException e2) {
                            Logging.e(TAG, "Cannot retrieve encoder capabilities", e2);
                        }
                    } else {
                        continue;
                    }
                }
            }
        }
        return null;
    }

    MediaCodecVideoEncoder() {
    }

    private void checkOnMediaCodecThread() {
        if (this.mediaCodecThread.getId() == Thread.currentThread().getId()) {
            return;
        }
        throw new RuntimeException("MediaCodecVideoEncoder previously operated on " + this.mediaCodecThread + " but is now called on " + Thread.currentThread());
    }

    public static void printStackTrace() {
        Thread thread;
        MediaCodecVideoEncoder mediaCodecVideoEncoder = runningInstance;
        if (mediaCodecVideoEncoder == null || (thread = mediaCodecVideoEncoder.mediaCodecThread) == null) {
            return;
        }
        StackTraceElement[] stackTrace = thread.getStackTrace();
        if (stackTrace.length > 0) {
            Logging.d(TAG, "MediaCodecVideoEncoder stacks trace:");
            for (StackTraceElement stackTraceElement : stackTrace) {
                Logging.d(TAG, stackTraceElement.toString());
            }
        }
    }

    @Nullable
    static MediaCodec createByCodecName(String str) {
        try {
            return MediaCodec.createByCodecName(str);
        } catch (Exception unused) {
            return null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:43:0x00de  */
    /* JADX WARN: Code duplicated, block: B:46:0x00f1  */
    /* JADX WARN: Code duplicated, block: B:60:0x012e  */
    /* JADX WARN: Code duplicated, block: B:64:0x01a1 A[Catch: IllegalStateException -> 0x021e, TryCatch #0 {IllegalStateException -> 0x021e, blocks: (B:62:0x017b, B:64:0x01a1, B:65:0x01af, B:67:0x01cb, B:69:0x01d5, B:71:0x01dc, B:72:0x01fb), top: B:82:0x017b }] */
    /* JADX WARN: Code duplicated, block: B:67:0x01cb A[Catch: IllegalStateException -> 0x021e, TryCatch #0 {IllegalStateException -> 0x021e, blocks: (B:62:0x017b, B:64:0x01a1, B:65:0x01af, B:67:0x01cb, B:69:0x01d5, B:71:0x01dc, B:72:0x01fb), top: B:82:0x017b }] */
    /* JADX WARN: Code duplicated, block: B:69:0x01d5 A[Catch: IllegalStateException -> 0x021e, TryCatch #0 {IllegalStateException -> 0x021e, blocks: (B:62:0x017b, B:64:0x01a1, B:65:0x01af, B:67:0x01cb, B:69:0x01d5, B:71:0x01dc, B:72:0x01fb), top: B:82:0x017b }] */
    /* JADX WARN: Code duplicated, block: B:71:0x01dc A[Catch: IllegalStateException -> 0x021e, TryCatch #0 {IllegalStateException -> 0x021e, blocks: (B:62:0x017b, B:64:0x01a1, B:65:0x01af, B:67:0x01cb, B:69:0x01d5, B:71:0x01dc, B:72:0x01fb), top: B:82:0x017b }] */
    /* JADX WARN: Code duplicated, block: B:78:0x0229  */
    /* JADX WARN: Instruction removed from duplicated block: B:43:0x00de, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:78:0x0229, please report this as an issue */
    boolean initEncode(VideoCodecType videoCodecType, int i, int i2, int i3, int i4, int i5, @Nullable EglBase14.Context context) {
        EncoderProperties encoderPropertiesFindHwEncoder;
        boolean z;
        String str;
        int i6;
        boolean z2;
        boolean z3;
        String str2;
        boolean z4;
        MediaFormat mediaFormatCreateVideoFormat;
        MediaCodec mediaCodecCreateByCodecName;
        boolean z5 = context != null;
        Logging.d(TAG, "Java initEncode: " + videoCodecType + ". Profile: " + i + " : " + i2 + " x " + i3 + ". @ " + i4 + " kbps. Fps: " + i5 + ". Encode from texture : " + z5);
        this.profile = i;
        this.width = i2;
        this.height = i3;
        if (this.mediaCodecThread != null) {
            throw new RuntimeException("Forgot to release()?");
        }
        if (videoCodecType == VideoCodecType.VIDEO_CODEC_VP8) {
            encoderPropertiesFindHwEncoder = findHwEncoder(VP8_MIME_TYPE, vp8HwList(), z5 ? supportedSurfaceColorList : supportedColorList);
            str = VP8_MIME_TYPE;
        } else {
            if (videoCodecType == VideoCodecType.VIDEO_CODEC_VP9) {
                MediaCodecProperties[] mediaCodecPropertiesArr = vp9HwList;
                int[] iArr = z5 ? supportedSurfaceColorList : supportedColorList;
                str = VP9_MIME_TYPE;
                encoderPropertiesFindHwEncoder = findHwEncoder(VP9_MIME_TYPE, mediaCodecPropertiesArr, iArr);
            } else if (videoCodecType == VideoCodecType.VIDEO_CODEC_H264) {
                EncoderProperties encoderPropertiesFindHwEncoder2 = findHwEncoder(H264_MIME_TYPE, h264HwList(), z5 ? supportedSurfaceColorList : supportedColorList);
                if (i == H264Profile.CONSTRAINED_HIGH.getValue()) {
                    if (findHwEncoder(H264_MIME_TYPE, h264HighProfileHwList, z5 ? supportedSurfaceColorList : supportedColorList) != null) {
                        Logging.d(TAG, "High profile H.264 encoder supported.");
                        z2 = true;
                    } else {
                        Logging.d(TAG, "High profile H.264 encoder requested, but not supported. Use baseline.");
                        z2 = false;
                    }
                } else {
                    z2 = false;
                }
                str = H264_MIME_TYPE;
                i6 = 20;
                z = z2;
                encoderPropertiesFindHwEncoder = encoderPropertiesFindHwEncoder2;
            } else {
                encoderPropertiesFindHwEncoder = null;
                z = false;
                str = null;
                i6 = 0;
            }
            if (encoderPropertiesFindHwEncoder != null) {
                throw new RuntimeException("Can not find HW encoder for " + videoCodecType);
            }
            runningInstance = this;
            this.colorFormat = encoderPropertiesFindHwEncoder.colorFormat;
            BitrateAdjustmentType bitrateAdjustmentType = encoderPropertiesFindHwEncoder.bitrateAdjustmentType;
            this.bitrateAdjustmentType = bitrateAdjustmentType;
            int iMin = bitrateAdjustmentType != BitrateAdjustmentType.FRAMERATE_ADJUSTMENT ? Math.min(i5, 30) : 30;
            z3 = z5;
            this.forcedKeyFrameMs = 0L;
            this.lastKeyFrameMs = -1L;
            if (videoCodecType == VideoCodecType.VIDEO_CODEC_VP8 || !encoderPropertiesFindHwEncoder.codecName.startsWith(qcomVp8HwProperties.codecPrefix)) {
                str2 = "  Format: ";
                z4 = z;
            } else {
                str2 = "  Format: ";
                z4 = z;
                if (Build.VERSION.SDK_INT == 22) {
                    this.forcedKeyFrameMs = 15000L;
                } else if (Build.VERSION.SDK_INT == 23) {
                    this.forcedKeyFrameMs = QCOM_VP8_KEY_FRAME_INTERVAL_ANDROID_M_MS;
                } else if (Build.VERSION.SDK_INT > 23) {
                    this.forcedKeyFrameMs = 15000L;
                }
            }
            Logging.d(TAG, "Color format: " + this.colorFormat + ". Bitrate adjustment: " + this.bitrateAdjustmentType + ". Key frame interval: " + this.forcedKeyFrameMs + " . Initial fps: " + iMin);
            int i7 = i4 * 1000;
            this.targetBitrateBps = i7;
            this.targetFps = iMin;
            this.bitrateAccumulatorMax = ((double) i7) / 8.0d;
            this.bitrateAccumulator = 0.0d;
            this.bitrateObservationTimeMs = 0.0d;
            this.bitrateAdjustmentScaleExp = 0;
            this.mediaCodecThread = Thread.currentThread();
            try {
                mediaFormatCreateVideoFormat = MediaFormat.createVideoFormat(str, i2, i3);
                mediaFormatCreateVideoFormat.setInteger("bitrate", this.targetBitrateBps);
                mediaFormatCreateVideoFormat.setInteger("bitrate-mode", 2);
                mediaFormatCreateVideoFormat.setInteger("color-format", encoderPropertiesFindHwEncoder.colorFormat);
                mediaFormatCreateVideoFormat.setInteger("frame-rate", this.targetFps);
                mediaFormatCreateVideoFormat.setInteger("i-frame-interval", i6);
                if (z4) {
                    mediaFormatCreateVideoFormat.setInteger(Scopes.PROFILE, 8);
                    mediaFormatCreateVideoFormat.setInteger("level", 256);
                }
                Logging.d(TAG, str2 + mediaFormatCreateVideoFormat);
                mediaCodecCreateByCodecName = createByCodecName(encoderPropertiesFindHwEncoder.codecName);
                this.mediaCodec = mediaCodecCreateByCodecName;
                this.type = videoCodecType;
                if (mediaCodecCreateByCodecName == null) {
                    Logging.e(TAG, "Can not create media encoder");
                    release();
                    return false;
                }
                mediaCodecCreateByCodecName.configure(mediaFormatCreateVideoFormat, (Surface) null, (MediaCrypto) null, 1);
                if (z3) {
                    this.eglBase = new EglBase14(context, EglBase.CONFIG_RECORDABLE);
                    Surface surfaceCreateInputSurface = this.mediaCodec.createInputSurface();
                    this.inputSurface = surfaceCreateInputSurface;
                    this.eglBase.createSurface(surfaceCreateInputSurface);
                    this.drawer = new GlRectDrawer();
                }
                this.mediaCodec.start();
                this.outputBuffers = this.mediaCodec.getOutputBuffers();
                Logging.d(TAG, "Output buffers: " + this.outputBuffers.length);
                return true;
            } catch (IllegalStateException e) {
                Logging.e(TAG, "initEncode failed", e);
                release();
                return false;
            }
        }
        z = false;
        i6 = 100;
        if (encoderPropertiesFindHwEncoder != null) {
            throw new RuntimeException("Can not find HW encoder for " + videoCodecType);
        }
        runningInstance = this;
        this.colorFormat = encoderPropertiesFindHwEncoder.colorFormat;
        BitrateAdjustmentType bitrateAdjustmentType2 = encoderPropertiesFindHwEncoder.bitrateAdjustmentType;
        this.bitrateAdjustmentType = bitrateAdjustmentType2;
        if (bitrateAdjustmentType2 != BitrateAdjustmentType.FRAMERATE_ADJUSTMENT) {
        }
        z3 = z5;
        this.forcedKeyFrameMs = 0L;
        this.lastKeyFrameMs = -1L;
        if (videoCodecType == VideoCodecType.VIDEO_CODEC_VP8) {
            str2 = "  Format: ";
            z4 = z;
        } else {
            str2 = "  Format: ";
            z4 = z;
        }
        Logging.d(TAG, "Color format: " + this.colorFormat + ". Bitrate adjustment: " + this.bitrateAdjustmentType + ". Key frame interval: " + this.forcedKeyFrameMs + " . Initial fps: " + iMin);
        int i8 = i4 * 1000;
        this.targetBitrateBps = i8;
        this.targetFps = iMin;
        this.bitrateAccumulatorMax = ((double) i8) / 8.0d;
        this.bitrateAccumulator = 0.0d;
        this.bitrateObservationTimeMs = 0.0d;
        this.bitrateAdjustmentScaleExp = 0;
        this.mediaCodecThread = Thread.currentThread();
        mediaFormatCreateVideoFormat = MediaFormat.createVideoFormat(str, i2, i3);
        mediaFormatCreateVideoFormat.setInteger("bitrate", this.targetBitrateBps);
        mediaFormatCreateVideoFormat.setInteger("bitrate-mode", 2);
        mediaFormatCreateVideoFormat.setInteger("color-format", encoderPropertiesFindHwEncoder.colorFormat);
        mediaFormatCreateVideoFormat.setInteger("frame-rate", this.targetFps);
        mediaFormatCreateVideoFormat.setInteger("i-frame-interval", i6);
        if (z4) {
            mediaFormatCreateVideoFormat.setInteger(Scopes.PROFILE, 8);
            mediaFormatCreateVideoFormat.setInteger("level", 256);
        }
        Logging.d(TAG, str2 + mediaFormatCreateVideoFormat);
        mediaCodecCreateByCodecName = createByCodecName(encoderPropertiesFindHwEncoder.codecName);
        this.mediaCodec = mediaCodecCreateByCodecName;
        this.type = videoCodecType;
        if (mediaCodecCreateByCodecName == null) {
            Logging.e(TAG, "Can not create media encoder");
            release();
            return false;
        }
        mediaCodecCreateByCodecName.configure(mediaFormatCreateVideoFormat, (Surface) null, (MediaCrypto) null, 1);
        if (z3) {
            this.eglBase = new EglBase14(context, EglBase.CONFIG_RECORDABLE);
            Surface surfaceCreateInputSurface2 = this.mediaCodec.createInputSurface();
            this.inputSurface = surfaceCreateInputSurface2;
            this.eglBase.createSurface(surfaceCreateInputSurface2);
            this.drawer = new GlRectDrawer();
        }
        this.mediaCodec.start();
        this.outputBuffers = this.mediaCodec.getOutputBuffers();
        Logging.d(TAG, "Output buffers: " + this.outputBuffers.length);
        return true;
    }

    ByteBuffer[] getInputBuffers() {
        ByteBuffer[] inputBuffers = this.mediaCodec.getInputBuffers();
        Logging.d(TAG, "Input buffers: " + inputBuffers.length);
        return inputBuffers;
    }

    /* JADX WARN: Code duplicated, block: B:12:0x0022  */
    void checkKeyFrameRequired(boolean z, long j) {
        boolean z2;
        long j2 = (j + 500) / 1000;
        if (this.lastKeyFrameMs < 0) {
            this.lastKeyFrameMs = j2;
        }
        if (z) {
            z2 = false;
        } else {
            long j3 = this.forcedKeyFrameMs;
            if (j3 <= 0 || j2 <= this.lastKeyFrameMs + j3) {
                z2 = false;
            } else {
                z2 = true;
            }
        }
        if (z || z2) {
            if (z) {
                Logging.d(TAG, "Sync frame request");
            } else {
                Logging.d(TAG, "Sync frame forced");
            }
            Bundle bundle = new Bundle();
            bundle.putInt("request-sync", 0);
            this.mediaCodec.setParameters(bundle);
            this.lastKeyFrameMs = j2;
        }
    }

    boolean encodeBuffer(boolean z, int i, int i2, long j) {
        checkOnMediaCodecThread();
        try {
            checkKeyFrameRequired(z, j);
            this.mediaCodec.queueInputBuffer(i, 0, i2, j, 0);
            return true;
        } catch (IllegalStateException e) {
            Logging.e(TAG, "encodeBuffer failed", e);
            return false;
        }
    }

    boolean encodeTexture(boolean z, int i, float[] fArr, long j) {
        checkOnMediaCodecThread();
        try {
            checkKeyFrameRequired(z, j);
            this.eglBase.makeCurrent();
            GLES20.glClear(16384);
            GlRectDrawer glRectDrawer = this.drawer;
            int i2 = this.width;
            int i3 = this.height;
            glRectDrawer.drawOes(i, fArr, i2, i3, 0, 0, i2, i3);
            this.eglBase.swapBuffers(TimeUnit.MICROSECONDS.toNanos(j));
            return true;
        } catch (RuntimeException e) {
            Logging.e(TAG, "encodeTexture failed", e);
            return false;
        }
    }

    boolean encodeFrame(long j, boolean z, VideoFrame videoFrame, int i, long j2) {
        checkOnMediaCodecThread();
        try {
            checkKeyFrameRequired(z, j2);
            VideoFrame.Buffer buffer = videoFrame.getBuffer();
            if (buffer instanceof VideoFrame.TextureBuffer) {
                VideoFrame.TextureBuffer textureBuffer = (VideoFrame.TextureBuffer) buffer;
                this.eglBase.makeCurrent();
                GLES20.glClear(16384);
                GlRectDrawer glRectDrawer = this.drawer;
                Matrix matrix = new Matrix();
                int i2 = this.width;
                int i3 = this.height;
                VideoFrameDrawer.drawTexture(glRectDrawer, textureBuffer, matrix, i2, i3, 0, 0, i2, i3);
                this.eglBase.swapBuffers(TimeUnit.MICROSECONDS.toNanos(j2));
            } else {
                VideoFrame.I420Buffer i420 = buffer.toI420();
                int i4 = (this.height + 1) / 2;
                ByteBuffer dataY = i420.getDataY();
                ByteBuffer dataU = i420.getDataU();
                ByteBuffer dataV = i420.getDataV();
                int strideY = i420.getStrideY();
                int strideU = i420.getStrideU();
                int strideV = i420.getStrideV();
                if (dataY.capacity() < this.height * strideY) {
                    throw new RuntimeException("Y-plane buffer size too small.");
                }
                if (dataU.capacity() < strideU * i4) {
                    throw new RuntimeException("U-plane buffer size too small.");
                }
                if (dataV.capacity() < i4 * strideV) {
                    throw new RuntimeException("V-plane buffer size too small.");
                }
                nativeFillInputBuffer(j, i, dataY, strideY, dataU, strideU, dataV, strideV);
                i420.release();
                this.mediaCodec.queueInputBuffer(i, 0, ((this.width * this.height) * 3) / 2, j2, 0);
            }
            return true;
        } catch (RuntimeException e) {
            Logging.e(TAG, "encodeFrame failed", e);
            return false;
        }
    }

    void release() {
        Logging.d(TAG, "Java releaseEncoder");
        checkOnMediaCodecThread();
        final C1CaughtException c1CaughtException = new C1CaughtException();
        boolean z = false;
        if (this.mediaCodec != null) {
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            new Thread(new Runnable() { // from class: tvi.webrtc.MediaCodecVideoEncoder.1
                @Override // java.lang.Runnable
                public void run() {
                    Logging.d(MediaCodecVideoEncoder.TAG, "Java releaseEncoder on release thread");
                    try {
                        MediaCodecVideoEncoder.this.mediaCodec.stop();
                    } catch (Exception e) {
                        Logging.e(MediaCodecVideoEncoder.TAG, "Media encoder stop failed", e);
                    }
                    try {
                        MediaCodecVideoEncoder.this.mediaCodec.release();
                    } catch (Exception e2) {
                        Logging.e(MediaCodecVideoEncoder.TAG, "Media encoder release failed", e2);
                        c1CaughtException.e = e2;
                    }
                    Logging.d(MediaCodecVideoEncoder.TAG, "Java releaseEncoder on release thread done");
                    countDownLatch.countDown();
                }
            }).start();
            if (!ThreadUtils.awaitUninterruptibly(countDownLatch, 5000L)) {
                Logging.e(TAG, "Media encoder release timeout");
                z = true;
            }
            this.mediaCodec = null;
        }
        this.mediaCodecThread = null;
        GlRectDrawer glRectDrawer = this.drawer;
        if (glRectDrawer != null) {
            glRectDrawer.release();
            this.drawer = null;
        }
        EglBase14 eglBase14 = this.eglBase;
        if (eglBase14 != null) {
            eglBase14.release();
            this.eglBase = null;
        }
        Surface surface = this.inputSurface;
        if (surface != null) {
            surface.release();
            this.inputSurface = null;
        }
        runningInstance = null;
        if (z) {
            codecErrors++;
            if (errorCallback != null) {
                Logging.e(TAG, "Invoke codec error callback. Errors: " + codecErrors);
                errorCallback.onMediaCodecVideoEncoderCriticalError(codecErrors);
            }
            throw new RuntimeException("Media encoder release timeout.");
        }
        if (c1CaughtException.e != null) {
            RuntimeException runtimeException = new RuntimeException(c1CaughtException.e);
            runtimeException.setStackTrace(ThreadUtils.concatStackTraces(c1CaughtException.e.getStackTrace(), runtimeException.getStackTrace()));
            throw runtimeException;
        }
        Logging.d(TAG, "Java releaseEncoder done");
    }

    /* JADX INFO: renamed from: tvi.webrtc.MediaCodecVideoEncoder$1CaughtException, reason: invalid class name */
    class C1CaughtException {
        Exception e;

        C1CaughtException() {
        }
    }

    private boolean setRates(int i, int i2) {
        int i3;
        checkOnMediaCodecThread();
        int bitrateScale = i * 1000;
        if (this.bitrateAdjustmentType == BitrateAdjustmentType.DYNAMIC_ADJUSTMENT) {
            double d = bitrateScale;
            this.bitrateAccumulatorMax = d / 8.0d;
            int i4 = this.targetBitrateBps;
            if (i4 > 0 && bitrateScale < i4) {
                this.bitrateAccumulator = (this.bitrateAccumulator * d) / ((double) i4);
            }
        }
        this.targetBitrateBps = bitrateScale;
        this.targetFps = i2;
        if (this.bitrateAdjustmentType == BitrateAdjustmentType.FRAMERATE_ADJUSTMENT && (i3 = this.targetFps) > 0) {
            bitrateScale = (this.targetBitrateBps * 30) / i3;
            Logging.v(TAG, "setRates: " + i + " -> " + (bitrateScale / 1000) + " kbps. Fps: " + this.targetFps);
        } else if (this.bitrateAdjustmentType == BitrateAdjustmentType.DYNAMIC_ADJUSTMENT) {
            Logging.v(TAG, "setRates: " + i + " kbps. Fps: " + this.targetFps + ". ExpScale: " + this.bitrateAdjustmentScaleExp);
            int i5 = this.bitrateAdjustmentScaleExp;
            if (i5 != 0) {
                bitrateScale = (int) (((double) bitrateScale) * getBitrateScale(i5));
            }
        } else {
            Logging.v(TAG, "setRates: " + i + " kbps. Fps: " + this.targetFps);
        }
        try {
            Bundle bundle = new Bundle();
            bundle.putInt("video-bitrate", bitrateScale);
            this.mediaCodec.setParameters(bundle);
            return true;
        } catch (IllegalStateException e) {
            Logging.e(TAG, "setRates failed", e);
            return false;
        }
    }

    int dequeueInputBuffer() {
        checkOnMediaCodecThread();
        try {
            return this.mediaCodec.dequeueInputBuffer(0L);
        } catch (IllegalStateException e) {
            Logging.e(TAG, "dequeueIntputBuffer failed", e);
            return -2;
        }
    }

    static class OutputBufferInfo {
        public final ByteBuffer buffer;
        public final int index;
        public final boolean isKeyFrame;
        public final long presentationTimestampUs;

        public OutputBufferInfo(int i, ByteBuffer byteBuffer, boolean z, long j) {
            this.index = i;
            this.buffer = byteBuffer;
            this.isKeyFrame = z;
            this.presentationTimestampUs = j;
        }

        int getIndex() {
            return this.index;
        }

        ByteBuffer getBuffer() {
            return this.buffer;
        }

        boolean isKeyFrame() {
            return this.isKeyFrame;
        }

        long getPresentationTimestampUs() {
            return this.presentationTimestampUs;
        }
    }

    @Nullable
    OutputBufferInfo dequeueOutputBuffer() {
        checkOnMediaCodecThread();
        try {
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            int iDequeueOutputBuffer = this.mediaCodec.dequeueOutputBuffer(bufferInfo, 0L);
            if (iDequeueOutputBuffer >= 0) {
                if ((bufferInfo.flags & 2) != 0) {
                    Logging.d(TAG, "Config frame generated. Offset: " + bufferInfo.offset + ". Size: " + bufferInfo.size);
                    this.configData = ByteBuffer.allocateDirect(bufferInfo.size);
                    this.outputBuffers[iDequeueOutputBuffer].position(bufferInfo.offset);
                    this.outputBuffers[iDequeueOutputBuffer].limit(bufferInfo.offset + bufferInfo.size);
                    this.configData.put(this.outputBuffers[iDequeueOutputBuffer]);
                    String str = "";
                    int i = 0;
                    while (true) {
                        if (i >= (bufferInfo.size < 8 ? bufferInfo.size : 8)) {
                            break;
                        }
                        str = str + Integer.toHexString(this.configData.get(i) & UByte.MAX_VALUE) + " ";
                        i++;
                    }
                    Logging.d(TAG, str);
                    this.mediaCodec.releaseOutputBuffer(iDequeueOutputBuffer, false);
                    iDequeueOutputBuffer = this.mediaCodec.dequeueOutputBuffer(bufferInfo, 0L);
                }
            }
            if (iDequeueOutputBuffer < 0) {
                if (iDequeueOutputBuffer == -3) {
                    this.outputBuffers = this.mediaCodec.getOutputBuffers();
                    return dequeueOutputBuffer();
                }
                if (iDequeueOutputBuffer == -2) {
                    return dequeueOutputBuffer();
                }
                if (iDequeueOutputBuffer == -1) {
                    return null;
                }
                throw new RuntimeException("dequeueOutputBuffer: " + iDequeueOutputBuffer);
            }
            ByteBuffer byteBufferDuplicate = this.outputBuffers[iDequeueOutputBuffer].duplicate();
            byteBufferDuplicate.position(bufferInfo.offset);
            byteBufferDuplicate.limit(bufferInfo.offset + bufferInfo.size);
            reportEncodedFrame(bufferInfo.size);
            boolean z = (bufferInfo.flags & 1) != 0;
            if (z) {
                Logging.d(TAG, "Sync frame generated");
            }
            if (z && this.type == VideoCodecType.VIDEO_CODEC_H264) {
                Logging.d(TAG, "Appending config frame of size " + this.configData.capacity() + " to output buffer with offset " + bufferInfo.offset + ", size " + bufferInfo.size);
                ByteBuffer byteBufferAllocateDirect = ByteBuffer.allocateDirect(this.configData.capacity() + bufferInfo.size);
                this.configData.rewind();
                byteBufferAllocateDirect.put(this.configData);
                byteBufferAllocateDirect.put(byteBufferDuplicate);
                byteBufferAllocateDirect.position(0);
                return new OutputBufferInfo(iDequeueOutputBuffer, byteBufferAllocateDirect, z, bufferInfo.presentationTimeUs);
            }
            return new OutputBufferInfo(iDequeueOutputBuffer, byteBufferDuplicate.slice(), z, bufferInfo.presentationTimeUs);
        } catch (IllegalStateException e) {
            Logging.e(TAG, "dequeueOutputBuffer failed", e);
            return new OutputBufferInfo(-1, null, false, -1L);
        }
    }

    private double getBitrateScale(int i) {
        return Math.pow(BITRATE_CORRECTION_MAX_SCALE, ((double) i) / 20.0d);
    }

    private void reportEncodedFrame(int i) {
        if (this.targetFps == 0 || this.bitrateAdjustmentType != BitrateAdjustmentType.DYNAMIC_ADJUSTMENT) {
            return;
        }
        double d = this.targetBitrateBps;
        int i2 = this.targetFps;
        double d2 = this.bitrateAccumulator + (((double) i) - (d / (((double) i2) * 8.0d)));
        this.bitrateAccumulator = d2;
        this.bitrateObservationTimeMs += 1000.0d / ((double) i2);
        double d3 = this.bitrateAccumulatorMax * BITRATE_CORRECTION_SEC;
        double dMin = Math.min(d2, d3);
        this.bitrateAccumulator = dMin;
        this.bitrateAccumulator = Math.max(dMin, -d3);
        if (this.bitrateObservationTimeMs > 3000.0d) {
            Logging.d(TAG, "Acc: " + ((int) this.bitrateAccumulator) + ". Max: " + ((int) this.bitrateAccumulatorMax) + ". ExpScale: " + this.bitrateAdjustmentScaleExp);
            double d4 = this.bitrateAccumulator;
            double d5 = this.bitrateAccumulatorMax;
            boolean z = true;
            if (d4 > d5) {
                this.bitrateAdjustmentScaleExp -= (int) ((d4 / d5) + 0.5d);
                this.bitrateAccumulator = d5;
            } else if (d4 < (-d5)) {
                this.bitrateAdjustmentScaleExp += (int) (((-d4) / d5) + 0.5d);
                this.bitrateAccumulator = -d5;
            } else {
                z = false;
            }
            if (z) {
                int iMin = Math.min(this.bitrateAdjustmentScaleExp, 20);
                this.bitrateAdjustmentScaleExp = iMin;
                this.bitrateAdjustmentScaleExp = Math.max(iMin, -20);
                Logging.d(TAG, "Adjusting bitrate scale to " + this.bitrateAdjustmentScaleExp + ". Value: " + getBitrateScale(this.bitrateAdjustmentScaleExp));
                setRates(this.targetBitrateBps / 1000, this.targetFps);
            }
            this.bitrateObservationTimeMs = 0.0d;
        }
    }

    boolean releaseOutputBuffer(int i) {
        checkOnMediaCodecThread();
        try {
            this.mediaCodec.releaseOutputBuffer(i, false);
            return true;
        } catch (IllegalStateException e) {
            Logging.e(TAG, "releaseOutputBuffer failed", e);
            return false;
        }
    }

    int getColorFormat() {
        return this.colorFormat;
    }

    static boolean isTextureBuffer(VideoFrame.Buffer buffer) {
        return buffer instanceof VideoFrame.TextureBuffer;
    }
}
