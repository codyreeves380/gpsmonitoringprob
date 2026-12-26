package com.twilio.video;

import android.os.Handler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/* JADX INFO: loaded from: classes.dex */
public class LocalParticipant implements Participant {
    private static final Logger logger = Logger.getLogger(LocalParticipant.class);
    private final List<AudioTrackPublication> audioTrackPublications;
    private final List<DataTrackPublication> dataTrackPublications;
    private final Handler handler;
    private final String identity;
    private final List<LocalAudioTrackPublication> localAudioTrackPublications;
    private final List<LocalDataTrackPublication> localDataTrackPublications;
    private final List<LocalVideoTrackPublication> localVideoTrackPublications;
    private long nativeLocalParticipantHandle;
    private final String sid;
    private final String signalingRegion;
    private final List<VideoTrackPublication> videoTrackPublications;
    private NetworkQualityLevel networkQualityLevel = NetworkQualityLevel.NETWORK_QUALITY_LEVEL_UNKNOWN;
    private final AtomicReference<Listener> listenerReference = new AtomicReference<>(null);
    final Listener localParticipantListenerProxy = new AnonymousClass1();

    public interface Listener {

        /* JADX INFO: renamed from: com.twilio.video.LocalParticipant$Listener$-CC, reason: invalid class name */
        public final /* synthetic */ class CC {
            public static void $default$onNetworkQualityLevelChanged(Listener _this, LocalParticipant localParticipant, NetworkQualityLevel networkQualityLevel) {
            }
        }

        void onAudioTrackPublicationFailed(LocalParticipant localParticipant, LocalAudioTrack localAudioTrack, TwilioException twilioException);

        void onAudioTrackPublished(LocalParticipant localParticipant, LocalAudioTrackPublication localAudioTrackPublication);

        void onDataTrackPublicationFailed(LocalParticipant localParticipant, LocalDataTrack localDataTrack, TwilioException twilioException);

        void onDataTrackPublished(LocalParticipant localParticipant, LocalDataTrackPublication localDataTrackPublication);

        void onNetworkQualityLevelChanged(LocalParticipant localParticipant, NetworkQualityLevel networkQualityLevel);

        void onVideoTrackPublicationFailed(LocalParticipant localParticipant, LocalVideoTrack localVideoTrack, TwilioException twilioException);

        void onVideoTrackPublished(LocalParticipant localParticipant, LocalVideoTrackPublication localVideoTrackPublication);
    }

    private native boolean nativePublishAudioTrack(long j, LocalAudioTrack localAudioTrack, LocalTrackPublicationOptions localTrackPublicationOptions, long j2);

    private native boolean nativePublishDataTrack(long j, LocalDataTrack localDataTrack, LocalTrackPublicationOptions localTrackPublicationOptions, long j2);

    private native boolean nativePublishVideoTrack(long j, LocalVideoTrack localVideoTrack, LocalTrackPublicationOptions localTrackPublicationOptions, long j2);

    private native void nativeRelease(long j);

    private native void nativeSetEncodingParameters(long j, EncodingParameters encodingParameters);

    private native boolean nativeUnpublishAudioTrack(long j, long j2);

    private native boolean nativeUnpublishDataTrack(long j, long j2);

    private native boolean nativeUnpublishVideoTrack(long j, long j2);

    /* JADX INFO: renamed from: com.twilio.video.LocalParticipant$1, reason: invalid class name */
    class AnonymousClass1 implements Listener {
        AnonymousClass1() {
        }

        @Override // com.twilio.video.LocalParticipant.Listener
        public void onAudioTrackPublished(final LocalParticipant localParticipant, final LocalAudioTrackPublication localAudioTrackPublication) {
            checkPublishedCallback(localParticipant, localAudioTrackPublication, "onAudioTrackPublished");
            LocalParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.LocalParticipant$1$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m111x82056ae1(localAudioTrackPublication, localParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackPublished$0$com-twilio-video-LocalParticipant$1, reason: not valid java name */
        /* synthetic */ void m111x82056ae1(LocalAudioTrackPublication localAudioTrackPublication, LocalParticipant localParticipant) {
            LocalParticipant.logger.d("onAudioTrackPublished");
            LocalParticipant.this.audioTrackPublications.add(localAudioTrackPublication);
            LocalParticipant.this.localAudioTrackPublications.add(localAudioTrackPublication);
            Listener listener = (Listener) LocalParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackPublished(localParticipant, localAudioTrackPublication);
            }
        }

        @Override // com.twilio.video.LocalParticipant.Listener
        public void onAudioTrackPublicationFailed(final LocalParticipant localParticipant, final LocalAudioTrack localAudioTrack, final TwilioException twilioException) {
            checkPublicationFailedCallback(localParticipant, localAudioTrack, twilioException, "onAudioTrackPublicationFailed");
            LocalParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.LocalParticipant$1$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m110x8e76c2bd(localParticipant, localAudioTrack, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackPublicationFailed$1$com-twilio-video-LocalParticipant$1, reason: not valid java name */
        /* synthetic */ void m110x8e76c2bd(LocalParticipant localParticipant, LocalAudioTrack localAudioTrack, TwilioException twilioException) {
            LocalParticipant.logger.d("onAudioTrackPublicationFailed");
            Listener listener = (Listener) LocalParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackPublicationFailed(localParticipant, localAudioTrack, twilioException);
            }
        }

        @Override // com.twilio.video.LocalParticipant.Listener
        public void onVideoTrackPublished(final LocalParticipant localParticipant, final LocalVideoTrackPublication localVideoTrackPublication) {
            checkPublishedCallback(localParticipant, localVideoTrackPublication, "onVideoTrackPublished");
            LocalParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.LocalParticipant$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m116x477ff208(localVideoTrackPublication, localParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackPublished$2$com-twilio-video-LocalParticipant$1, reason: not valid java name */
        /* synthetic */ void m116x477ff208(LocalVideoTrackPublication localVideoTrackPublication, LocalParticipant localParticipant) {
            LocalParticipant.logger.d("onAudioTrackPublished");
            LocalParticipant.this.videoTrackPublications.add(localVideoTrackPublication);
            LocalParticipant.this.localVideoTrackPublications.add(localVideoTrackPublication);
            Listener listener = (Listener) LocalParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackPublished(localParticipant, localVideoTrackPublication);
            }
        }

        @Override // com.twilio.video.LocalParticipant.Listener
        public void onVideoTrackPublicationFailed(final LocalParticipant localParticipant, final LocalVideoTrack localVideoTrack, final TwilioException twilioException) {
            checkPublicationFailedCallback(localParticipant, localVideoTrack, twilioException, "onVideoTrackPublicationFailed");
            LocalParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.LocalParticipant$1$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m115xd8f554e4(localParticipant, localVideoTrack, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackPublicationFailed$3$com-twilio-video-LocalParticipant$1, reason: not valid java name */
        /* synthetic */ void m115xd8f554e4(LocalParticipant localParticipant, LocalVideoTrack localVideoTrack, TwilioException twilioException) {
            LocalParticipant.logger.d("onVideoTrackPublicationFailed");
            Listener listener = (Listener) LocalParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackPublicationFailed(localParticipant, localVideoTrack, twilioException);
            }
        }

        @Override // com.twilio.video.LocalParticipant.Listener
        public void onDataTrackPublished(final LocalParticipant localParticipant, final LocalDataTrackPublication localDataTrackPublication) {
            checkPublishedCallback(localParticipant, localDataTrackPublication, "onDataTrackPublished");
            LocalParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.LocalParticipant$1$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m113x4d80fb31(localDataTrackPublication, localParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackPublished$4$com-twilio-video-LocalParticipant$1, reason: not valid java name */
        /* synthetic */ void m113x4d80fb31(LocalDataTrackPublication localDataTrackPublication, LocalParticipant localParticipant) {
            LocalParticipant.logger.d("onDataTrackPublished");
            LocalParticipant.this.dataTrackPublications.add(localDataTrackPublication);
            LocalParticipant.this.localDataTrackPublications.add(localDataTrackPublication);
            Listener listener = (Listener) LocalParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackPublished(localParticipant, localDataTrackPublication);
            }
        }

        @Override // com.twilio.video.LocalParticipant.Listener
        public void onDataTrackPublicationFailed(final LocalParticipant localParticipant, final LocalDataTrack localDataTrack, final TwilioException twilioException) {
            checkPublicationFailedCallback(localParticipant, localDataTrack, twilioException, "onDataTrackPublicationFailed");
            LocalParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.LocalParticipant$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m112x66e1470d(localParticipant, localDataTrack, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackPublicationFailed$5$com-twilio-video-LocalParticipant$1, reason: not valid java name */
        /* synthetic */ void m112x66e1470d(LocalParticipant localParticipant, LocalDataTrack localDataTrack, TwilioException twilioException) {
            LocalParticipant.logger.d("onDataTrackPublicationFailed");
            Listener listener = (Listener) LocalParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackPublicationFailed(localParticipant, localDataTrack, twilioException);
            }
        }

        @Override // com.twilio.video.LocalParticipant.Listener
        public void onNetworkQualityLevelChanged(final LocalParticipant localParticipant, final NetworkQualityLevel networkQualityLevel) {
            LocalParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.LocalParticipant$1$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m114x2b2dd427(localParticipant, networkQualityLevel);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onNetworkQualityLevelChanged$6$com-twilio-video-LocalParticipant$1, reason: not valid java name */
        /* synthetic */ void m114x2b2dd427(LocalParticipant localParticipant, NetworkQualityLevel networkQualityLevel) {
            LocalParticipant.logger.d("onNetworkQualityLevelChanged");
            Listener listener = (Listener) LocalParticipant.this.listenerReference.get();
            localParticipant.networkQualityLevel = networkQualityLevel;
            if (listener != null) {
                listener.onNetworkQualityLevelChanged(localParticipant, networkQualityLevel);
            }
        }

        private void checkPublishedCallback(LocalParticipant localParticipant, TrackPublication trackPublication, String str) {
            Preconditions.checkState(localParticipant != null, "Received null local participant in %s", str);
            Preconditions.checkState(trackPublication != null, "Received null track publication in %s", str);
        }

        private void checkPublicationFailedCallback(LocalParticipant localParticipant, Track track, TwilioException twilioException, String str) {
            Preconditions.checkState(localParticipant != null, "Received null local participant in %s", str);
            Preconditions.checkState(track != null, "Received null track in %s", str);
            Preconditions.checkState(twilioException != null, "Received null exception in %s", str);
        }
    }

    @Override // com.twilio.video.Participant
    public String getSid() {
        return this.sid;
    }

    @Override // com.twilio.video.Participant
    public String getIdentity() {
        return this.identity;
    }

    @Override // com.twilio.video.Participant
    public NetworkQualityLevel getNetworkQualityLevel() {
        return this.networkQualityLevel;
    }

    public String getSignalingRegion() {
        return this.signalingRegion;
    }

    @Override // com.twilio.video.Participant
    public synchronized List<AudioTrackPublication> getAudioTracks() {
        return Collections.unmodifiableList(this.audioTrackPublications);
    }

    @Override // com.twilio.video.Participant
    public synchronized List<VideoTrackPublication> getVideoTracks() {
        return Collections.unmodifiableList(this.videoTrackPublications);
    }

    @Override // com.twilio.video.Participant
    public synchronized List<DataTrackPublication> getDataTracks() {
        return Collections.unmodifiableList(this.dataTrackPublications);
    }

    public synchronized List<LocalAudioTrackPublication> getLocalAudioTracks() {
        return Collections.unmodifiableList(this.localAudioTrackPublications);
    }

    public synchronized List<LocalVideoTrackPublication> getLocalVideoTracks() {
        return Collections.unmodifiableList(this.localVideoTrackPublications);
    }

    public synchronized List<LocalDataTrackPublication> getLocalDataTracks() {
        return Collections.unmodifiableList(this.localDataTrackPublications);
    }

    public synchronized boolean publishTrack(LocalAudioTrack localAudioTrack) {
        return publishTrack(localAudioTrack, new LocalTrackPublicationOptions(TrackPriority.STANDARD));
    }

    public synchronized boolean publishTrack(LocalAudioTrack localAudioTrack, LocalTrackPublicationOptions localTrackPublicationOptions) {
        Preconditions.checkNotNull(localAudioTrack, "LocalAudioTrack must not be null");
        Preconditions.checkNotNull(localTrackPublicationOptions, "LocalTrackPublicationOptions must not be null");
        Preconditions.checkArgument(!localAudioTrack.isReleased(), "LocalAudioTrack must not be released");
        return !isReleased() && nativePublishAudioTrack(this.nativeLocalParticipantHandle, localAudioTrack, localTrackPublicationOptions, localAudioTrack.getNativeHandle());
    }

    public synchronized boolean publishTrack(LocalVideoTrack localVideoTrack) {
        return publishTrack(localVideoTrack, new LocalTrackPublicationOptions(TrackPriority.STANDARD));
    }

    public synchronized boolean publishTrack(LocalVideoTrack localVideoTrack, LocalTrackPublicationOptions localTrackPublicationOptions) {
        Preconditions.checkNotNull(localVideoTrack, "LocalVideoTrack must not be null");
        Preconditions.checkNotNull(localTrackPublicationOptions, "LocalTrackPublicationOptions must not be null");
        Preconditions.checkArgument(!localVideoTrack.isReleased(), "LocalVideoTrack must not be released");
        return !isReleased() && nativePublishVideoTrack(this.nativeLocalParticipantHandle, localVideoTrack, localTrackPublicationOptions, localVideoTrack.getNativeHandle());
    }

    public synchronized boolean publishTrack(LocalDataTrack localDataTrack) {
        return publishTrack(localDataTrack, new LocalTrackPublicationOptions(TrackPriority.STANDARD));
    }

    public synchronized boolean publishTrack(LocalDataTrack localDataTrack, LocalTrackPublicationOptions localTrackPublicationOptions) {
        Preconditions.checkNotNull(localDataTrack, "LocalDataTrack must not be null");
        Preconditions.checkNotNull(localTrackPublicationOptions, "LocalTrackPublicationOptions must not be null");
        Preconditions.checkArgument(!localDataTrack.isReleased(), "LocalDataTrack must not be released");
        return !isReleased() && nativePublishDataTrack(this.nativeLocalParticipantHandle, localDataTrack, localTrackPublicationOptions, localDataTrack.getNativeHandle());
    }

    public synchronized boolean unpublishTrack(LocalAudioTrack localAudioTrack) {
        Preconditions.checkNotNull(localAudioTrack, "LocalAudioTrack must not be null");
        Preconditions.checkArgument(!localAudioTrack.isReleased(), "LocalAudioTrack must not be released");
        if (isReleased()) {
            return false;
        }
        removePublishedAudioTrack(localAudioTrack);
        return nativeUnpublishAudioTrack(this.nativeLocalParticipantHandle, localAudioTrack.getNativeHandle());
    }

    public synchronized boolean unpublishTrack(LocalVideoTrack localVideoTrack) {
        Preconditions.checkNotNull(localVideoTrack, "LocalVideoTrack must not be null");
        Preconditions.checkArgument(!localVideoTrack.isReleased(), "LocalVideoTrack must not be released");
        if (isReleased()) {
            return false;
        }
        removePublishedVideoTrack(localVideoTrack);
        return nativeUnpublishVideoTrack(this.nativeLocalParticipantHandle, localVideoTrack.getNativeHandle());
    }

    public synchronized boolean unpublishTrack(LocalDataTrack localDataTrack) {
        Preconditions.checkNotNull(localDataTrack, "LocalDataTrack must not be null");
        Preconditions.checkArgument(!localDataTrack.isReleased(), "LocalDataTrack must not be released");
        if (isReleased()) {
            return false;
        }
        removePublishedDataTrack(localDataTrack);
        return nativeUnpublishDataTrack(this.nativeLocalParticipantHandle, localDataTrack.getNativeHandle());
    }

    public void setListener(Listener listener) {
        Preconditions.checkNotNull(listener, "Listener must not be null");
        this.listenerReference.set(listener);
    }

    public synchronized void setEncodingParameters(EncodingParameters encodingParameters) {
        if (!isReleased()) {
            nativeSetEncodingParameters(this.nativeLocalParticipantHandle, encodingParameters);
        } else {
            logger.w("Cannot set encoding parameters after disconnected from a room");
        }
    }

    LocalParticipant(long j, String str, String str2, String str3, List<LocalAudioTrackPublication> list, List<LocalVideoTrackPublication> list2, List<LocalDataTrackPublication> list3, Handler handler) {
        Preconditions.checkNotNull(str, "SID must not be null");
        Preconditions.checkArgument(!str.isEmpty(), "SID must not be empty");
        Preconditions.checkNotNull(str2, "Identity must not be null");
        Preconditions.checkNotNull(str3, "Signaling region must not be null");
        this.nativeLocalParticipantHandle = j;
        this.sid = str;
        this.identity = str2;
        this.signalingRegion = str3;
        this.localAudioTrackPublications = list;
        this.audioTrackPublications = new ArrayList(list.size());
        addAudioTracks(list);
        this.localVideoTrackPublications = list2;
        this.videoTrackPublications = new ArrayList(list2.size());
        addVideoTracks(list2);
        this.localDataTrackPublications = list3;
        this.dataTrackPublications = new ArrayList(list3.size());
        addDataTracks(list3);
        this.handler = handler;
    }

    synchronized void release() {
        if (!isReleased()) {
            Iterator<LocalAudioTrackPublication> it = this.localAudioTrackPublications.iterator();
            while (it.hasNext()) {
                it.next().release();
            }
            Iterator<LocalDataTrackPublication> it2 = this.localDataTrackPublications.iterator();
            while (it2.hasNext()) {
                it2.next().release();
            }
            Iterator<LocalVideoTrackPublication> it3 = this.localVideoTrackPublications.iterator();
            while (it3.hasNext()) {
                it3.next().release();
            }
            nativeRelease(this.nativeLocalParticipantHandle);
            this.nativeLocalParticipantHandle = 0L;
        }
    }

    boolean isReleased() {
        return this.nativeLocalParticipantHandle == 0;
    }

    private void addAudioTracks(List<LocalAudioTrackPublication> list) {
        this.audioTrackPublications.addAll(list);
    }

    private void addVideoTracks(List<LocalVideoTrackPublication> list) {
        this.videoTrackPublications.addAll(list);
    }

    private void addDataTracks(List<LocalDataTrackPublication> list) {
        this.dataTrackPublications.addAll(list);
    }

    private void removePublishedAudioTrack(LocalAudioTrack localAudioTrack) {
        for (LocalAudioTrackPublication localAudioTrackPublication : this.localAudioTrackPublications) {
            if (localAudioTrack.equals(localAudioTrackPublication.getLocalAudioTrack())) {
                this.audioTrackPublications.remove(localAudioTrackPublication);
                this.localAudioTrackPublications.remove(localAudioTrackPublication);
                localAudioTrackPublication.release();
                return;
            }
        }
    }

    private void removePublishedVideoTrack(LocalVideoTrack localVideoTrack) {
        for (LocalVideoTrackPublication localVideoTrackPublication : this.localVideoTrackPublications) {
            if (localVideoTrack.equals(localVideoTrackPublication.getLocalVideoTrack())) {
                this.videoTrackPublications.remove(localVideoTrackPublication);
                this.localVideoTrackPublications.remove(localVideoTrackPublication);
                localVideoTrackPublication.release();
                return;
            }
        }
    }

    private void removePublishedDataTrack(LocalDataTrack localDataTrack) {
        for (LocalDataTrackPublication localDataTrackPublication : this.localDataTrackPublications) {
            if (localDataTrack.equals(localDataTrackPublication.getLocalDataTrack())) {
                this.dataTrackPublications.remove(localDataTrackPublication);
                this.localDataTrackPublications.remove(localDataTrackPublication);
                localDataTrackPublication.release();
                return;
            }
        }
    }
}
