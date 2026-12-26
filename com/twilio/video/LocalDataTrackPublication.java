package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
public class LocalDataTrackPublication implements DataTrackPublication {
    private final LocalDataTrack localDataTrack;
    private long nativeLocalDataTrackPublicationContext;
    private TrackPriority priority;
    private final String sid;

    private native void nativeRelease(long j);

    private native void nativeSetPriority(long j, TrackPriority trackPriority);

    LocalDataTrackPublication(String str, LocalDataTrack localDataTrack, TrackPriority trackPriority, long j) {
        Preconditions.checkNotNull(str, "SID must not be null");
        Preconditions.checkArgument(!str.isEmpty(), "SID must not be empty");
        Preconditions.checkNotNull(localDataTrack, "Local data track must not be null");
        Preconditions.checkNotNull(trackPriority, "priority should not be null");
        this.sid = str;
        this.localDataTrack = localDataTrack;
        this.priority = trackPriority;
        this.nativeLocalDataTrackPublicationContext = j;
    }

    @Override // com.twilio.video.TrackPublication
    public String getTrackSid() {
        return this.sid;
    }

    @Override // com.twilio.video.TrackPublication
    public String getTrackName() {
        return this.localDataTrack.getName();
    }

    @Override // com.twilio.video.TrackPublication
    public boolean isTrackEnabled() {
        return this.localDataTrack.isEnabled();
    }

    @Override // com.twilio.video.DataTrackPublication
    public DataTrack getDataTrack() {
        return this.localDataTrack;
    }

    public LocalDataTrack getLocalDataTrack() {
        return this.localDataTrack;
    }

    public TrackPriority getPriority() {
        return this.priority;
    }

    public void setPriority(TrackPriority trackPriority) {
        this.priority = trackPriority;
        if (isReleased()) {
            return;
        }
        nativeSetPriority(this.nativeLocalDataTrackPublicationContext, trackPriority);
    }

    synchronized void release() {
        if (!isReleased()) {
            nativeRelease(this.nativeLocalDataTrackPublicationContext);
            this.nativeLocalDataTrackPublicationContext = 0L;
        }
    }

    synchronized boolean isReleased() {
        return this.nativeLocalDataTrackPublicationContext == 0;
    }
}
