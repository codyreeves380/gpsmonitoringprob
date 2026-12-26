package tvi.webrtc;

/* JADX INFO: loaded from: classes2.dex */
@JNINamespace("webrtc::jni")
public class TurnCustomizer {
    final long nativeTurnCustomizer;

    private static native void nativeFreeTurnCustomizer(long j);

    public TurnCustomizer(long j) {
        this.nativeTurnCustomizer = j;
    }

    public void dispose() {
        nativeFreeTurnCustomizer(this.nativeTurnCustomizer);
    }

    long getNativeTurnCustomizer() {
        return this.nativeTurnCustomizer;
    }
}
