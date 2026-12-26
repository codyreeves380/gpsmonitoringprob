package tvi.webrtc;

/* JADX INFO: loaded from: classes2.dex */
@JNINamespace("webrtc::jni")
public class VideoEncoderFallback extends WrappedNativeVideoEncoder {
    private final VideoEncoder fallback;
    private final VideoEncoder primary;

    private static native long nativeCreateEncoder(VideoEncoder videoEncoder, VideoEncoder videoEncoder2);

    @Override // tvi.webrtc.WrappedNativeVideoEncoder, tvi.webrtc.VideoEncoder
    public /* bridge */ /* synthetic */ VideoCodecStatus encode(VideoFrame videoFrame, VideoEncoder.EncodeInfo encodeInfo) {
        return super.encode(videoFrame, encodeInfo);
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder, tvi.webrtc.VideoEncoder
    public /* bridge */ /* synthetic */ String getImplementationName() {
        return super.getImplementationName();
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder, tvi.webrtc.VideoEncoder
    public /* bridge */ /* synthetic */ VideoEncoder.ScalingSettings getScalingSettings() {
        return super.getScalingSettings();
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder, tvi.webrtc.VideoEncoder
    public /* bridge */ /* synthetic */ VideoCodecStatus initEncode(VideoEncoder.Settings settings, VideoEncoder.Callback callback) {
        return super.initEncode(settings, callback);
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder, tvi.webrtc.VideoEncoder
    public /* bridge */ /* synthetic */ VideoCodecStatus release() {
        return super.release();
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder, tvi.webrtc.VideoEncoder
    public /* bridge */ /* synthetic */ VideoCodecStatus setChannelParameters(short s, long j) {
        return super.setChannelParameters(s, j);
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder, tvi.webrtc.VideoEncoder
    public /* bridge */ /* synthetic */ VideoCodecStatus setRateAllocation(VideoEncoder.BitrateAllocation bitrateAllocation, int i) {
        return super.setRateAllocation(bitrateAllocation, i);
    }

    public VideoEncoderFallback(VideoEncoder videoEncoder, VideoEncoder videoEncoder2) {
        this.fallback = videoEncoder;
        this.primary = videoEncoder2;
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder
    long createNativeEncoder() {
        return nativeCreateEncoder(this.fallback, this.primary);
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder
    boolean isSoftwareEncoder() {
        return isWrappedSoftwareEncoder(this.primary);
    }
}
