package tvi.webrtc;

/* JADX INFO: loaded from: classes2.dex */
@JNINamespace("webrtc::jni")
class VP8Decoder extends WrappedNativeVideoDecoder {
    static native long nativeCreateDecoder();

    VP8Decoder() {
    }

    @Override // tvi.webrtc.WrappedNativeVideoDecoder
    long createNativeDecoder() {
        return nativeCreateDecoder();
    }
}
