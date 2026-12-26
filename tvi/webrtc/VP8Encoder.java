package tvi.webrtc;

/* JADX INFO: loaded from: classes2.dex */
@JNINamespace("webrtc::jni")
class VP8Encoder extends WrappedNativeVideoEncoder {
    static native long nativeCreateEncoder();

    @Override // tvi.webrtc.WrappedNativeVideoEncoder
    boolean isSoftwareEncoder() {
        return true;
    }

    VP8Encoder() {
    }

    @Override // tvi.webrtc.WrappedNativeVideoEncoder
    long createNativeEncoder() {
        return nativeCreateEncoder();
    }
}
