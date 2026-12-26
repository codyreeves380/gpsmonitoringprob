package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
public class RemoteVideoTrackPublication implements VideoTrackPublication {
    private boolean enabled;
    private final String name;
    private TrackPriority publishPriority;
    private RemoteVideoTrack remoteVideoTrack;
    private final String sid;
    private boolean subscribed;

    RemoteVideoTrackPublication(boolean z, boolean z2, String str, String str2, TrackPriority trackPriority) {
        this.enabled = z2;
        this.subscribed = z;
        this.sid = str;
        this.name = str2;
        this.publishPriority = trackPriority;
    }

    @Override // com.twilio.video.TrackPublication
    public String getTrackSid() {
        return this.sid;
    }

    @Override // com.twilio.video.VideoTrackPublication
    public synchronized VideoTrack getVideoTrack() {
        return this.remoteVideoTrack;
    }

    @Override // com.twilio.video.TrackPublication
    public String getTrackName() {
        return this.name;
    }

    @Override // com.twilio.video.TrackPublication
    public synchronized boolean isTrackEnabled() {
        return this.enabled;
    }

    public synchronized boolean isTrackSubscribed() {
        return this.subscribed;
    }

    public synchronized TrackPriority getPublishPriority() {
        return this.publishPriority;
    }

    public synchronized RemoteVideoTrack getRemoteVideoTrack() {
        return this.remoteVideoTrack;
    }

    synchronized void setSubscribed(boolean z) {
        this.subscribed = z;
    }

    synchronized void setEnabled(boolean z) {
        this.enabled = z;
        RemoteVideoTrack remoteVideoTrack = this.remoteVideoTrack;
        if (remoteVideoTrack != null) {
            remoteVideoTrack.setEnabled(z);
        }
    }

    synchronized void setPublishPriority(TrackPriority trackPriority) {
        this.publishPriority = trackPriority;
    }

    synchronized void setRemoteVideoTrack(RemoteVideoTrack remoteVideoTrack) {
        this.remoteVideoTrack = remoteVideoTrack;
    }
}
