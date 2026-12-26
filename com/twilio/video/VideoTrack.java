package com.twilio.video;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public abstract class VideoTrack implements Track {
    private static final Logger logger = Logger.getLogger(VideoTrack.class);
    private boolean isEnabled;
    private final String name;
    private final tvi.webrtc.VideoTrack webRtcVideoTrack;
    private Map<VideoRenderer, tvi.webrtc.VideoRenderer> videoRenderersMap = new HashMap();
    private boolean isReleased = false;

    VideoTrack(tvi.webrtc.VideoTrack videoTrack, boolean z, String str) {
        this.isEnabled = z;
        this.name = str;
        this.webRtcVideoTrack = videoTrack;
    }

    public synchronized void addRenderer(VideoRenderer videoRenderer) {
        Preconditions.checkNotNull(videoRenderer, "Video renderer must not be null");
        if (!this.isReleased) {
            tvi.webrtc.VideoRenderer videoRendererCreateWebRtcVideoRenderer = createWebRtcVideoRenderer(videoRenderer);
            this.videoRenderersMap.put(videoRenderer, videoRendererCreateWebRtcVideoRenderer);
            tvi.webrtc.VideoTrack videoTrack = this.webRtcVideoTrack;
            if (videoTrack != null) {
                videoTrack.addRenderer(videoRendererCreateWebRtcVideoRenderer);
            }
        } else {
            logger.w("Attempting to add renderer to track that has been removed");
        }
    }

    public synchronized void removeRenderer(VideoRenderer videoRenderer) {
        Preconditions.checkNotNull(videoRenderer, "Video renderer must not be null");
        if (!this.isReleased) {
            tvi.webrtc.VideoRenderer videoRendererRemove = this.videoRenderersMap.remove(videoRenderer);
            tvi.webrtc.VideoTrack videoTrack = this.webRtcVideoTrack;
            if (videoTrack != null && videoRendererRemove != null) {
                videoTrack.removeRenderer(videoRendererRemove);
            }
        } else {
            logger.w("Attempting to remove renderer from track that has been removed");
        }
    }

    public synchronized List<VideoRenderer> getRenderers() {
        return new ArrayList(this.videoRenderersMap.keySet());
    }

    @Override // com.twilio.video.Track
    public boolean isEnabled() {
        return this.isEnabled;
    }

    @Override // com.twilio.video.Track
    public String getName() {
        return this.name;
    }

    synchronized void setEnabled(boolean z) {
        this.isEnabled = z;
    }

    synchronized void release() {
        if (!this.isReleased) {
            invalidateWebRtcTrack();
            this.videoRenderersMap.clear();
            this.isReleased = true;
        }
    }

    synchronized boolean isReleased() {
        return this.isReleased;
    }

    synchronized void invalidateWebRtcTrack() {
        if (this.webRtcVideoTrack != null) {
            Iterator<Map.Entry<VideoRenderer, tvi.webrtc.VideoRenderer>> it = this.videoRenderersMap.entrySet().iterator();
            while (it.hasNext()) {
                this.webRtcVideoTrack.removeRenderer(it.next().getValue());
            }
        }
    }

    synchronized tvi.webrtc.VideoTrack getWebRtcTrack() {
        return this.webRtcVideoTrack;
    }

    private tvi.webrtc.VideoRenderer createWebRtcVideoRenderer(VideoRenderer videoRenderer) {
        return new tvi.webrtc.VideoRenderer(new VideoRendererCallbackAdapter(videoRenderer));
    }

    private class VideoRendererCallbackAdapter implements tvi.webrtc.VideoRenderer.Callbacks {
        private final VideoRenderer videoRenderer;

        VideoRendererCallbackAdapter(VideoRenderer videoRenderer) {
            this.videoRenderer = videoRenderer;
        }

        @Override // tvi.webrtc.VideoRenderer.Callbacks
        public void renderFrame(tvi.webrtc.VideoRenderer.I420Frame i420Frame) {
            this.videoRenderer.renderFrame(new I420Frame(i420Frame));
        }
    }
}
