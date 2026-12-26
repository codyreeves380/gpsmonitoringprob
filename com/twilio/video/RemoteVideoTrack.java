package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
public class RemoteVideoTrack extends VideoTrack {
    private boolean isSwitchedOff;
    private long nativeRemoteVideoTrackContext;
    private TrackPriority priority;
    private final String sid;

    private native void nativeRelease(long j);

    private native void nativeSetPriority(long j, TrackPriority trackPriority);

    RemoteVideoTrack(tvi.webrtc.VideoTrack videoTrack, String str, String str2, boolean z, boolean z2, TrackPriority trackPriority, long j) {
        super(videoTrack, z, str2);
        this.sid = str;
        this.isSwitchedOff = z2;
        this.priority = trackPriority;
        this.nativeRemoteVideoTrackContext = j;
    }

    public String getSid() {
        return this.sid;
    }

    public boolean isSwitchedOff() {
        return this.isSwitchedOff;
    }

    public TrackPriority getPriority() {
        return this.priority;
    }

    public void setPriority(TrackPriority trackPriority) {
        this.priority = trackPriority;
        if (isReleased()) {
            return;
        }
        nativeSetPriority(this.nativeRemoteVideoTrackContext, trackPriority);
    }

    void setSwitchedOff(boolean z) {
        this.isSwitchedOff = z;
    }

    @Override // com.twilio.video.VideoTrack
    synchronized void release() {
        if (!isReleased()) {
            super.release();
            nativeRelease(this.nativeRemoteVideoTrackContext);
            this.nativeRemoteVideoTrackContext = 0L;
        }
    }

    @Override // com.twilio.video.VideoTrack
    synchronized boolean isReleased() {
        return this.nativeRemoteVideoTrackContext == 0 && super.isReleased();
    }
}
