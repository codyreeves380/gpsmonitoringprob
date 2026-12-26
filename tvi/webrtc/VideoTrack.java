package tvi.webrtc;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
@JNINamespace("webrtc::jni")
public class VideoTrack extends MediaStreamTrack {
    private final List<VideoRenderer> renderers;
    private final IdentityHashMap<VideoSink, Long> sinks;

    private static native void nativeAddSink(long j, long j2);

    private static native void nativeFreeSink(long j);

    private static native void nativeRemoveSink(long j, long j2);

    private static native long nativeWrapSink(VideoSink videoSink);

    public VideoTrack(long j) {
        super(j);
        this.renderers = new ArrayList();
        this.sinks = new IdentityHashMap<>();
    }

    public void addSink(VideoSink videoSink) {
        long jNativeWrapSink = nativeWrapSink(videoSink);
        this.sinks.put(videoSink, Long.valueOf(jNativeWrapSink));
        nativeAddSink(this.nativeTrack, jNativeWrapSink);
    }

    public void removeSink(VideoSink videoSink) {
        long jLongValue = this.sinks.remove(videoSink).longValue();
        if (jLongValue != 0) {
            nativeRemoveSink(this.nativeTrack, jLongValue);
            nativeFreeSink(jLongValue);
        }
    }

    public void addRenderer(VideoRenderer videoRenderer) {
        this.renderers.add(videoRenderer);
        nativeAddSink(this.nativeTrack, videoRenderer.nativeVideoRenderer);
    }

    public void removeRenderer(VideoRenderer videoRenderer) {
        if (this.renderers.remove(videoRenderer)) {
            nativeRemoveSink(this.nativeTrack, videoRenderer.nativeVideoRenderer);
            videoRenderer.dispose();
        }
    }

    @Override // tvi.webrtc.MediaStreamTrack
    public void dispose() {
        for (VideoRenderer videoRenderer : this.renderers) {
            nativeRemoveSink(this.nativeTrack, videoRenderer.nativeVideoRenderer);
            videoRenderer.dispose();
        }
        this.renderers.clear();
        Iterator<Long> it = this.sinks.values().iterator();
        while (it.hasNext()) {
            long jLongValue = it.next().longValue();
            nativeRemoveSink(this.nativeTrack, jLongValue);
            nativeFreeSink(jLongValue);
        }
        this.sinks.clear();
        super.dispose();
    }
}
