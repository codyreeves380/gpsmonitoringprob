package tvi.webrtc;

/* JADX INFO: loaded from: classes2.dex */
@JNINamespace("webrtc::jni")
class VP9Decoder extends WrappedNativeVideoDecoder {
    static native long nativeCreateDecoder();

    static native boolean nativeIsSupported();

    VP9Decoder() {
    }

    @Override // tvi.webrtc.WrappedNativeVideoDecoder
    long createNativeDecoder() {
        return nativeCreateDecoder();
    }
}
