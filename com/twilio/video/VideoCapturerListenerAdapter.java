package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
final class VideoCapturerListenerAdapter implements VideoCapturer.Listener {
    private final tvi.webrtc.VideoCapturer.CapturerObserver webRtcCapturerObserver;

    public VideoCapturerListenerAdapter(tvi.webrtc.VideoCapturer.CapturerObserver capturerObserver) {
        this.webRtcCapturerObserver = capturerObserver;
    }

    @Override // com.twilio.video.VideoCapturer.Listener
    public void onCapturerStarted(boolean z) {
        this.webRtcCapturerObserver.onCapturerStarted(z);
    }

    @Override // com.twilio.video.VideoCapturer.Listener
    public void onFrameCaptured(VideoFrame videoFrame) {
        if (videoFrame.webRtcVideoFrame != null) {
            this.webRtcCapturerObserver.onFrameCaptured(videoFrame.webRtcVideoFrame);
        } else {
            this.webRtcCapturerObserver.onByteBufferFrameCaptured(videoFrame.imageBuffer, videoFrame.dimensions.width, videoFrame.dimensions.height, videoFrame.orientation.getValue(), videoFrame.timestamp);
        }
    }
}
