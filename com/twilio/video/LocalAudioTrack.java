package com.twilio.video;

import android.content.Context;

/* JADX INFO: loaded from: classes.dex */
public class LocalAudioTrack extends AudioTrack {
    private static final Logger logger = Logger.getLogger(LocalAudioTrack.class);
    private final MediaFactory mediaFactory;
    private long nativeLocalAudioTrackHandle;
    private final String nativeTrackHash;

    private native void nativeEnable(long j, boolean z);

    private native boolean nativeIsEnabled(long j);

    private native void nativeRelease(long j);

    public static LocalAudioTrack create(Context context, boolean z) {
        return create(context, z, null, null);
    }

    public static LocalAudioTrack create(Context context, boolean z, AudioOptions audioOptions) {
        return create(context, z, audioOptions, null);
    }

    public static LocalAudioTrack create(Context context, boolean z, String str) {
        return create(context, z, null, str);
    }

    public static LocalAudioTrack create(Context context, boolean z, AudioOptions audioOptions, String str) {
        Preconditions.checkNotNull(context);
        Preconditions.checkState(Util.permissionGranted(context, "android.permission.RECORD_AUDIO"), "RECORD_AUDIO permission must be granted to create audio track");
        Object obj = new Object();
        MediaFactory mediaFactoryInstance = MediaFactory.instance(obj, context);
        LocalAudioTrack localAudioTrackCreateAudioTrack = mediaFactoryInstance.createAudioTrack(context, z, audioOptions, str);
        if (localAudioTrackCreateAudioTrack == null) {
            logger.e("Failed to create local audio track");
        }
        mediaFactoryInstance.release(obj);
        return localAudioTrackCreateAudioTrack;
    }

    @Override // com.twilio.video.AudioTrack, com.twilio.video.Track
    public synchronized boolean isEnabled() {
        if (!isReleased()) {
            return nativeIsEnabled(this.nativeLocalAudioTrackHandle);
        }
        logger.w("Local audio track is not enabled because it has been released");
        return false;
    }

    @Override // com.twilio.video.AudioTrack, com.twilio.video.Track
    public String getName() {
        return super.getName();
    }

    public synchronized void enable(boolean z) {
        if (!isReleased()) {
            nativeEnable(this.nativeLocalAudioTrackHandle, z);
        } else {
            logger.e("Cannot enable a local audio track that has been removed");
        }
    }

    @Override // com.twilio.video.AudioTrack
    public synchronized void release() {
        if (!isReleased()) {
            nativeRelease(this.nativeLocalAudioTrackHandle);
            this.nativeLocalAudioTrackHandle = 0L;
            this.mediaFactory.release(this);
        }
    }

    LocalAudioTrack(long j, String str, String str2, boolean z, Context context) {
        super(j, z, str2);
        this.nativeTrackHash = str;
        this.nativeLocalAudioTrackHandle = j;
        this.mediaFactory = MediaFactory.instance(this, context);
    }

    @Override // com.twilio.video.AudioTrack
    public synchronized void addSink(AudioSink audioSink) {
        Preconditions.checkState(!isReleased(), "Cannot add AudioSink to audio track that has been released");
        super.addSink(audioSink);
    }

    @Override // com.twilio.video.AudioTrack
    public synchronized void removeSink(AudioSink audioSink) {
        Preconditions.checkState(!isReleased(), "Cannot remove AudioSink from audio track that has been released");
        super.removeSink(audioSink);
    }

    @Override // com.twilio.video.AudioTrack
    boolean isReleased() {
        return this.nativeLocalAudioTrackHandle == 0;
    }

    String getNativeTrackHash() {
        return this.nativeTrackHash;
    }

    synchronized long getNativeHandle() {
        return this.nativeLocalAudioTrackHandle;
    }
}
