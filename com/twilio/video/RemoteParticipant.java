package com.twilio.video;

import android.os.Handler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/* JADX INFO: loaded from: classes.dex */
public class RemoteParticipant implements Participant {
    private static final Logger logger = Logger.getLogger(RemoteParticipant.class);
    private final List<AudioTrackPublication> audioTrackPublications;
    private final List<DataTrackPublication> dataTrackPublications;
    private final Handler handler;
    private final String identity;
    private long nativeParticipantContext;
    private final List<RemoteAudioTrackPublication> remoteAudioTrackPublications;
    private final List<RemoteDataTrackPublication> remoteDataTrackPublications;
    private final List<RemoteVideoTrackPublication> remoteVideoTrackPublications;
    private final String sid;
    private final List<VideoTrackPublication> videoTrackPublications;
    private NetworkQualityLevel networkQualityLevel = NetworkQualityLevel.NETWORK_QUALITY_LEVEL_UNKNOWN;
    private final AtomicReference<Listener> listenerReference = new AtomicReference<>(null);
    final Listener remoteParticipantListenerProxy = new AnonymousClass1();

    public interface Listener {

        /* JADX INFO: renamed from: com.twilio.video.RemoteParticipant$Listener$-CC, reason: invalid class name */
        public final /* synthetic */ class CC {
            public static void $default$onAudioTrackPublishPriorityChanged(Listener _this, RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, TrackPriority trackPriority) {
            }

            public static void $default$onDataTrackPublishPriorityChanged(Listener _this, RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, TrackPriority trackPriority) {
            }

            public static void $default$onNetworkQualityLevelChanged(Listener _this, RemoteParticipant remoteParticipant, NetworkQualityLevel networkQualityLevel) {
            }

            public static void $default$onVideoTrackPublishPriorityChanged(Listener _this, RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, TrackPriority trackPriority) {
            }

            public static void $default$onVideoTrackSwitchedOff(Listener _this, RemoteParticipant remoteParticipant, RemoteVideoTrack remoteVideoTrack) {
            }

            public static void $default$onVideoTrackSwitchedOn(Listener _this, RemoteParticipant remoteParticipant, RemoteVideoTrack remoteVideoTrack) {
            }
        }

        void onAudioTrackDisabled(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication);

        void onAudioTrackEnabled(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication);

        void onAudioTrackPublishPriorityChanged(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, TrackPriority trackPriority);

        void onAudioTrackPublished(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication);

        void onAudioTrackSubscribed(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteAudioTrack remoteAudioTrack);

        void onAudioTrackSubscriptionFailed(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, TwilioException twilioException);

        void onAudioTrackUnpublished(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication);

        void onAudioTrackUnsubscribed(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteAudioTrack remoteAudioTrack);

        void onDataTrackPublishPriorityChanged(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, TrackPriority trackPriority);

        void onDataTrackPublished(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication);

        void onDataTrackSubscribed(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, RemoteDataTrack remoteDataTrack);

        void onDataTrackSubscriptionFailed(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, TwilioException twilioException);

        void onDataTrackUnpublished(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication);

        void onDataTrackUnsubscribed(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, RemoteDataTrack remoteDataTrack);

        void onNetworkQualityLevelChanged(RemoteParticipant remoteParticipant, NetworkQualityLevel networkQualityLevel);

        void onVideoTrackDisabled(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication);

        void onVideoTrackEnabled(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication);

        void onVideoTrackPublishPriorityChanged(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, TrackPriority trackPriority);

        void onVideoTrackPublished(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication);

        void onVideoTrackSubscribed(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteVideoTrack remoteVideoTrack);

        void onVideoTrackSubscriptionFailed(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, TwilioException twilioException);

        void onVideoTrackSwitchedOff(RemoteParticipant remoteParticipant, RemoteVideoTrack remoteVideoTrack);

        void onVideoTrackSwitchedOn(RemoteParticipant remoteParticipant, RemoteVideoTrack remoteVideoTrack);

        void onVideoTrackUnpublished(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication);

        void onVideoTrackUnsubscribed(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteVideoTrack remoteVideoTrack);
    }

    private native boolean nativeIsConnected(long j);

    private native void nativeRelease(long j);

    /* JADX INFO: renamed from: com.twilio.video.RemoteParticipant$1, reason: invalid class name */
    class AnonymousClass1 implements Listener {
        AnonymousClass1() {
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackPublished(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackPublished");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda16
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m122x6263fc4e(remoteAudioTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackPublished$0$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m122x6263fc4e(RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackPublished");
            RemoteParticipant.this.audioTrackPublications.add(remoteAudioTrackPublication);
            RemoteParticipant.this.remoteAudioTrackPublications.add(remoteAudioTrackPublication);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackPublished(remoteParticipant, remoteAudioTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackUnpublished(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackUnpublished");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m125xfb0de946(remoteAudioTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackUnpublished$1$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m125xfb0de946(RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackUnpublished");
            RemoteParticipant.this.audioTrackPublications.remove(remoteAudioTrackPublication);
            RemoteParticipant.this.remoteAudioTrackPublications.remove(remoteAudioTrackPublication);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackUnpublished(remoteParticipant, remoteAudioTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackSubscribed(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication, final RemoteAudioTrack remoteAudioTrack) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackSubscribed");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m123xb26db5e(remoteAudioTrackPublication, remoteAudioTrack, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackSubscribed$2$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m123xb26db5e(RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteAudioTrack remoteAudioTrack, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackSubscribed");
            remoteAudioTrackPublication.setSubscribed(true);
            remoteAudioTrackPublication.setRemoteAudioTrack(remoteAudioTrack);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackSubscribed(remoteParticipant, remoteAudioTrackPublication, remoteAudioTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackSubscriptionFailed(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication, final TwilioException twilioException) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackSubscriptionFailed");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda19
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m124xe72b099d(remoteAudioTrackPublication, remoteParticipant, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackSubscriptionFailed$3$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m124xe72b099d(RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteParticipant remoteParticipant, TwilioException twilioException) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackSubscriptionFailed");
            remoteAudioTrackPublication.setSubscribed(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackSubscriptionFailed(remoteParticipant, remoteAudioTrackPublication, twilioException);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackUnsubscribed(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication, final RemoteAudioTrack remoteAudioTrack) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackUnsubscribed");
            remoteAudioTrack.release();
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m126x815ecf63(remoteAudioTrackPublication, remoteParticipant, remoteAudioTrack);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackUnsubscribed$4$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m126x815ecf63(RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteParticipant remoteParticipant, RemoteAudioTrack remoteAudioTrack) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackUnsubscribed");
            remoteAudioTrackPublication.setRemoteAudioTrack(null);
            remoteAudioTrackPublication.setSubscribed(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackUnsubscribed(remoteParticipant, remoteAudioTrackPublication, remoteAudioTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackPublishPriorityChanged(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication, final TrackPriority trackPriority) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackPublishPriorityChanged");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m121x7df929d4(remoteAudioTrackPublication, trackPriority, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackPublishPriorityChanged$5$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m121x7df929d4(RemoteAudioTrackPublication remoteAudioTrackPublication, TrackPriority trackPriority, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackPublishPriorityChanged");
            remoteAudioTrackPublication.setPublishPriority(trackPriority);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackPublishPriorityChanged(remoteParticipant, remoteAudioTrackPublication, trackPriority);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackPublished(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackPublished");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m137xd184cc83(remoteVideoTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackPublished$6$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m137xd184cc83(RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackPublished");
            RemoteParticipant.this.videoTrackPublications.add(remoteVideoTrackPublication);
            RemoteParticipant.this.remoteVideoTrackPublications.add(remoteVideoTrackPublication);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackPublished(remoteParticipant, remoteVideoTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackUnpublished(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackUnpublished");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m142x627786bb(remoteVideoTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackUnpublished$7$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m142x627786bb(RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackUnpublished");
            RemoteParticipant.this.videoTrackPublications.remove(remoteVideoTrackPublication);
            RemoteParticipant.this.remoteVideoTrackPublications.remove(remoteVideoTrackPublication);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackUnpublished(remoteParticipant, remoteVideoTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackSubscribed(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication, final RemoteVideoTrack remoteVideoTrack) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackSubscribed");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m138x1209f1fd(remoteVideoTrackPublication, remoteVideoTrack, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackSubscribed$8$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m138x1209f1fd(RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteVideoTrack remoteVideoTrack, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackSubscribed");
            remoteVideoTrackPublication.setSubscribed(true);
            remoteVideoTrackPublication.setRemoteVideoTrack(remoteVideoTrack);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackSubscribed(remoteParticipant, remoteVideoTrackPublication, remoteVideoTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackSubscriptionFailed(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication, final TwilioException twilioException) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackSubscriptionFailed");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m139x423b6b3c(remoteVideoTrackPublication, remoteParticipant, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackSubscriptionFailed$9$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m139x423b6b3c(RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteParticipant remoteParticipant, TwilioException twilioException) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackSubscriptionFailed");
            remoteVideoTrackPublication.setSubscribed(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackSubscriptionFailed(remoteParticipant, remoteVideoTrackPublication, twilioException);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackUnsubscribed(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication, final RemoteVideoTrack remoteVideoTrack) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackUnsubscribed");
            remoteVideoTrack.release();
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m143x714f6ad3(remoteVideoTrackPublication, remoteParticipant, remoteVideoTrack);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackUnsubscribed$10$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m143x714f6ad3(RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteParticipant remoteParticipant, RemoteVideoTrack remoteVideoTrack) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackUnsubscribed");
            remoteVideoTrackPublication.setRemoteVideoTrack(null);
            remoteVideoTrackPublication.setSubscribed(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackUnsubscribed(remoteParticipant, remoteVideoTrackPublication, remoteVideoTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackPublishPriorityChanged(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication, final TrackPriority trackPriority) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackPublishPriorityChanged");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m136xbc5bc620(remoteVideoTrackPublication, trackPriority, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackPublishPriorityChanged$11$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m136xbc5bc620(RemoteVideoTrackPublication remoteVideoTrackPublication, TrackPriority trackPriority, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackPublishPriorityChanged");
            remoteVideoTrackPublication.setPublishPriority(trackPriority);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackPublishPriorityChanged(remoteParticipant, remoteVideoTrackPublication, trackPriority);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackSwitchedOn(final RemoteParticipant remoteParticipant, final RemoteVideoTrack remoteVideoTrack) {
            Preconditions.checkState(remoteParticipant != null, "Received null remote participant in onVideoTrackSwitchedOn");
            Preconditions.checkState(remoteVideoTrack != null, "Received null remote video track in onVideoTrackSwitchedOn");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m141x5160c70(remoteVideoTrack, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackSwitchedOn$12$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m141x5160c70(RemoteVideoTrack remoteVideoTrack, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackSwitchedOn");
            remoteVideoTrack.setSwitchedOff(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackSwitchedOn(remoteParticipant, remoteVideoTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackSwitchedOff(final RemoteParticipant remoteParticipant, final RemoteVideoTrack remoteVideoTrack) {
            Preconditions.checkState(remoteParticipant != null, "Received null remote participant in onVideoTrackSwitchedOff");
            Preconditions.checkState(remoteVideoTrack != null, "Received null remote video track in onVideoTrackSwitchedOff");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda24
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m140x8b5156c1(remoteVideoTrack, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackSwitchedOff$13$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m140x8b5156c1(RemoteVideoTrack remoteVideoTrack, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackSwitchedOff");
            remoteVideoTrack.setSwitchedOff(true);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackSwitchedOff(remoteParticipant, remoteVideoTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onDataTrackPublished(final RemoteParticipant remoteParticipant, final RemoteDataTrackPublication remoteDataTrackPublication) {
            checkCallback(remoteParticipant, remoteDataTrackPublication, "onDataTrackPublished");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m128xe84e9b19(remoteDataTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackPublished$14$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m128xe84e9b19(RemoteDataTrackPublication remoteDataTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onDataTrackPublished");
            RemoteParticipant.this.dataTrackPublications.add(remoteDataTrackPublication);
            RemoteParticipant.this.remoteDataTrackPublications.add(remoteDataTrackPublication);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackPublished(remoteParticipant, remoteDataTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onDataTrackUnpublished(final RemoteParticipant remoteParticipant, final RemoteDataTrackPublication remoteDataTrackPublication) {
            checkCallback(remoteParticipant, remoteDataTrackPublication, "onDataTrackUnpublished");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m131x9b794f7f(remoteDataTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackUnpublished$15$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m131x9b794f7f(RemoteDataTrackPublication remoteDataTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onDataTrackUnpublished");
            RemoteParticipant.this.dataTrackPublications.remove(remoteDataTrackPublication);
            RemoteParticipant.this.remoteDataTrackPublications.remove(remoteDataTrackPublication);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackUnpublished(remoteParticipant, remoteDataTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onDataTrackSubscribed(final RemoteParticipant remoteParticipant, final RemoteDataTrackPublication remoteDataTrackPublication, final RemoteDataTrack remoteDataTrack) {
            checkCallback(remoteParticipant, remoteDataTrackPublication, "onDataTrackSubscribed");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda18
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m129xf57d13ad(remoteDataTrackPublication, remoteDataTrack, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackSubscribed$16$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m129xf57d13ad(RemoteDataTrackPublication remoteDataTrackPublication, RemoteDataTrack remoteDataTrack, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onDataTrackSubscribed");
            remoteDataTrackPublication.setSubscribed(true);
            remoteDataTrackPublication.setRemoteDataTrack(remoteDataTrack);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackSubscribed(remoteParticipant, remoteDataTrackPublication, remoteDataTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onDataTrackSubscriptionFailed(final RemoteParticipant remoteParticipant, final RemoteDataTrackPublication remoteDataTrackPublication, final TwilioException twilioException) {
            checkCallback(remoteParticipant, remoteDataTrackPublication, "onDataTrackSubscriptionFailed");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda15
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m130x458cdeac(remoteDataTrackPublication, remoteParticipant, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackSubscriptionFailed$17$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m130x458cdeac(RemoteDataTrackPublication remoteDataTrackPublication, RemoteParticipant remoteParticipant, TwilioException twilioException) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onDataTrackSubscriptionFailed");
            remoteDataTrackPublication.setSubscribed(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackSubscriptionFailed(remoteParticipant, remoteDataTrackPublication, twilioException);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onDataTrackUnsubscribed(final RemoteParticipant remoteParticipant, final RemoteDataTrackPublication remoteDataTrackPublication, final RemoteDataTrack remoteDataTrack) {
            checkCallback(remoteParticipant, remoteDataTrackPublication, "onDataTrackUnsubscribed");
            remoteDataTrack.release();
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda20
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m132xa14d2e04(remoteDataTrackPublication, remoteParticipant, remoteDataTrack);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackUnsubscribed$18$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m132xa14d2e04(RemoteDataTrackPublication remoteDataTrackPublication, RemoteParticipant remoteParticipant, RemoteDataTrack remoteDataTrack) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onDataTrackUnsubscribed");
            remoteDataTrackPublication.setRemoteDataTrack(null);
            remoteDataTrackPublication.setSubscribed(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackUnsubscribed(remoteParticipant, remoteDataTrackPublication, remoteDataTrack);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onDataTrackPublishPriorityChanged(final RemoteParticipant remoteParticipant, final RemoteDataTrackPublication remoteDataTrackPublication, final TrackPriority trackPriority) {
            checkCallback(remoteParticipant, remoteDataTrackPublication, "onDataTrackPublishPriorityChanged");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m127xc447d611(remoteDataTrackPublication, trackPriority, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDataTrackPublishPriorityChanged$19$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m127xc447d611(RemoteDataTrackPublication remoteDataTrackPublication, TrackPriority trackPriority, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onDataTrackPublishPriorityChanged");
            remoteDataTrackPublication.setPublishPriority(trackPriority);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onDataTrackPublishPriorityChanged(remoteParticipant, remoteDataTrackPublication, trackPriority);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackEnabled(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackEnabled");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda17
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m120x9f3f4aa5(remoteAudioTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackEnabled$20$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m120x9f3f4aa5(RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackEnabled");
            remoteAudioTrackPublication.setEnabled(true);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackEnabled(remoteParticipant, remoteAudioTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onAudioTrackDisabled(final RemoteParticipant remoteParticipant, final RemoteAudioTrackPublication remoteAudioTrackPublication) {
            checkCallback(remoteParticipant, remoteAudioTrackPublication, "onAudioTrackDisabled");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m119x3305de01(remoteAudioTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAudioTrackDisabled$21$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m119x3305de01(RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onAudioTrackDisabled");
            remoteAudioTrackPublication.setEnabled(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onAudioTrackDisabled(remoteParticipant, remoteAudioTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackEnabled(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackEnabled");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m135xf6408(remoteVideoTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackEnabled$22$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m135xf6408(RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackEnabled");
            remoteVideoTrackPublication.setEnabled(true);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackEnabled(remoteParticipant, remoteVideoTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onVideoTrackDisabled(final RemoteParticipant remoteParticipant, final RemoteVideoTrackPublication remoteVideoTrackPublication) {
            checkCallback(remoteParticipant, remoteVideoTrackPublication, "onVideoTrackDisabled");
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda22
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m134x1cdc3bba(remoteVideoTrackPublication, remoteParticipant);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onVideoTrackDisabled$23$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m134x1cdc3bba(RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteParticipant remoteParticipant) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onVideoTrackDisabled");
            remoteVideoTrackPublication.setEnabled(false);
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onVideoTrackDisabled(remoteParticipant, remoteVideoTrackPublication);
            }
        }

        @Override // com.twilio.video.RemoteParticipant.Listener
        public void onNetworkQualityLevelChanged(final RemoteParticipant remoteParticipant, final NetworkQualityLevel networkQualityLevel) {
            RemoteParticipant.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteParticipant$1$$ExternalSyntheticLambda23
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m133x4528174e(remoteParticipant, networkQualityLevel);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onNetworkQualityLevelChanged$24$com-twilio-video-RemoteParticipant$1, reason: not valid java name */
        /* synthetic */ void m133x4528174e(RemoteParticipant remoteParticipant, NetworkQualityLevel networkQualityLevel) {
            ThreadChecker.checkIsValidThread(RemoteParticipant.this.handler);
            RemoteParticipant.logger.d("onNetworkQualityLevelChanged");
            remoteParticipant.networkQualityLevel = networkQualityLevel;
            Listener listener = (Listener) RemoteParticipant.this.listenerReference.get();
            if (listener != null) {
                listener.onNetworkQualityLevelChanged(remoteParticipant, networkQualityLevel);
            }
        }

        private void checkCallback(RemoteParticipant remoteParticipant, TrackPublication trackPublication, String str) {
            Preconditions.checkState(remoteParticipant != null, "Received null remote participant in %s", str);
            Preconditions.checkState(trackPublication != null, "Received null track publication in %s", str);
        }
    }

    @Override // com.twilio.video.Participant
    public String getSid() {
        return this.sid;
    }

    RemoteParticipant(String str, String str2, List<RemoteAudioTrackPublication> list, List<RemoteVideoTrackPublication> list2, List<RemoteDataTrackPublication> list3, Handler handler, long j) {
        this.identity = str;
        this.sid = str2;
        this.remoteAudioTrackPublications = list;
        this.audioTrackPublications = new ArrayList(list.size());
        addAudioTracks(list);
        this.remoteVideoTrackPublications = list2;
        this.videoTrackPublications = new ArrayList(list2.size());
        addVideoTracks(list2);
        this.remoteDataTrackPublications = list3;
        this.dataTrackPublications = new ArrayList(list3.size());
        addDataTracks(list3);
        this.handler = handler;
        this.nativeParticipantContext = j;
    }

    @Override // com.twilio.video.Participant
    public String getIdentity() {
        return this.identity;
    }

    @Override // com.twilio.video.Participant
    public NetworkQualityLevel getNetworkQualityLevel() {
        return this.networkQualityLevel;
    }

    @Override // com.twilio.video.Participant
    public List<AudioTrackPublication> getAudioTracks() {
        return Collections.unmodifiableList(this.audioTrackPublications);
    }

    @Override // com.twilio.video.Participant
    public List<VideoTrackPublication> getVideoTracks() {
        return Collections.unmodifiableList(this.videoTrackPublications);
    }

    @Override // com.twilio.video.Participant
    public List<DataTrackPublication> getDataTracks() {
        return Collections.unmodifiableList(this.dataTrackPublications);
    }

    public List<RemoteAudioTrackPublication> getRemoteAudioTracks() {
        return Collections.unmodifiableList(this.remoteAudioTrackPublications);
    }

    public List<RemoteVideoTrackPublication> getRemoteVideoTracks() {
        return Collections.unmodifiableList(this.remoteVideoTrackPublications);
    }

    public List<RemoteDataTrackPublication> getRemoteDataTracks() {
        return Collections.unmodifiableList(this.remoteDataTrackPublications);
    }

    public void setListener(Listener listener) {
        Preconditions.checkNotNull(listener, "Listener must not be null");
        this.listenerReference.set(listener);
    }

    public synchronized boolean isConnected() {
        if (isReleased()) {
            return false;
        }
        return nativeIsConnected(this.nativeParticipantContext);
    }

    synchronized void release() {
        if (!isReleased()) {
            Iterator<RemoteAudioTrackPublication> it = this.remoteAudioTrackPublications.iterator();
            while (it.hasNext()) {
                RemoteAudioTrack remoteAudioTrack = it.next().getRemoteAudioTrack();
                if (remoteAudioTrack != null) {
                    remoteAudioTrack.release();
                }
            }
            Iterator<RemoteVideoTrackPublication> it2 = this.remoteVideoTrackPublications.iterator();
            while (it2.hasNext()) {
                RemoteVideoTrack remoteVideoTrack = it2.next().getRemoteVideoTrack();
                if (remoteVideoTrack != null) {
                    remoteVideoTrack.release();
                }
            }
            nativeRelease(this.nativeParticipantContext);
            this.nativeParticipantContext = 0L;
        }
    }

    boolean isReleased() {
        return this.nativeParticipantContext == 0;
    }

    private void addAudioTracks(List<RemoteAudioTrackPublication> list) {
        this.audioTrackPublications.addAll(list);
    }

    private void addVideoTracks(List<RemoteVideoTrackPublication> list) {
        this.videoTrackPublications.addAll(list);
    }

    private void addDataTracks(List<RemoteDataTrackPublication> list) {
        this.dataTrackPublications.addAll(list);
    }
}
