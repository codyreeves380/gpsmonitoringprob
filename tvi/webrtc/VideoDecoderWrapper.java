package tvi.webrtc;

/* JADX INFO: loaded from: classes2.dex */
class VideoDecoderWrapper {
    /* JADX INFO: Access modifiers changed from: private */
    @NativeClassQualifiedName("webrtc::jni::VideoDecoderWrapper")
    public static native void nativeOnDecodedFrame(long j, VideoFrame videoFrame, Integer num, Integer num2);

    VideoDecoderWrapper() {
    }

    static VideoDecoder.Callback createDecoderCallback(final long j) {
        return new VideoDecoder.Callback() { // from class: tvi.webrtc.VideoDecoderWrapper$$ExternalSyntheticLambda0
            @Override // tvi.webrtc.VideoDecoder.Callback
            public final void onDecodedFrame(VideoFrame videoFrame, Integer num, Integer num2) {
                VideoDecoderWrapper.nativeOnDecodedFrame(j, videoFrame, num, num2);
            }
        };
    }
}
