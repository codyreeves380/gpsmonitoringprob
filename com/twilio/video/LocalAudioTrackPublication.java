package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
public class LocalAudioTrackPublication implements AudioTrackPublication {
    private final LocalAudioTrack localAudioTrack;
    private long nativeLocalAudioTrackPublicationContext;
    private TrackPriority priority;
    private final String sid;

    private native void nativeRelease(long j);

    private native void nativeSetPriority(long j, TrackPriority trackPriority);

    LocalAudioTrackPublication(String str, LocalAudioTrack localAudioTrack, TrackPriority trackPriority, long j) {
        Preconditions.checkNotNull(str, "SID must not be null");
        Preconditions.checkNotNull(localAudioTrack, "Local audio track must not be null");
        Preconditions.checkArgument(!str.isEmpty(), "SID must not be empty");
        Preconditions.checkNotNull(trackPriority, "priority should not be null");
        this.sid = str;
        this.localAudioTrack = localAudioTrack;
        this.priority = trackPriority;
        this.nativeLocalAudioTrackPublicationContext = j;
    }

    @Override // com.twilio.video.TrackPublication
    public String getTrackSid() {
        return this.sid;
    }

    @Override // com.twilio.video.TrackPublication
    public String getTrackName() {
        return this.localAudioTrack.getName();
    }

    @Override // com.twilio.video.TrackPublication
    public boolean isTrackEnabled() {
        return this.localAudioTrack.isEnabled();
    }

    @Override // com.twilio.video.AudioTrackPublication
    public AudioTrack getAudioTrack() {
        return this.localAudioTrack;
    }

    public LocalAudioTrack getLocalAudioTrack() {
        return this.localAudioTrack;
    }

    public TrackPriority getPriority() {
        return this.priority;
    }

    public void setPriority(TrackPriority trackPriority) {
        this.priority = trackPriority;
        if (isReleased()) {
            return;
        }
        nativeSetPriority(this.nativeLocalAudioTrackPublicationContext, trackPriority);
    }

    synchronized void release() {
        if (!isReleased()) {
            nativeRelease(this.nativeLocalAudioTrackPublicationContext);
            this.nativeLocalAudioTrackPublicationContext = 0L;
        }
    }

    synchronized boolean isReleased() {
        return this.nativeLocalAudioTrackPublicationContext == 0;
    }
}
