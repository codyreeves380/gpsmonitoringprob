package com.twilio.video;

import android.content.Context;
import android.os.Handler;
import android.util.Pair;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import tvi.webrtc.voiceengine.WebRtcAudioManager;

/* JADX INFO: loaded from: classes.dex */
public class Room {
    private static final Field blacklistDeviceForOpenSLESUsageField;
    private static final Field blacklistDeviceForOpenSLESUsageIsOverriddenField;
    private static final Logger logger = Logger.getLogger(Room.class);
    private Context context;
    private RemoteParticipant dominantSpeaker;
    private final Handler handler;
    private final Listener listener;
    private LocalParticipant localParticipant;
    private MediaFactory mediaFactory;
    private String name;
    private long nativeRoomDelegate;
    private String mediaRegion = null;
    private Map<String, RemoteParticipant> participantMap = new HashMap();
    private final Listener roomListenerProxy = new AnonymousClass1();
    private final StatsListener statsListenerProxy = new StatsListener() { // from class: com.twilio.video.Room$$ExternalSyntheticLambda1
        @Override // com.twilio.video.StatsListener
        public final void onStats(List list) {
            this.f$0.m144lambda$new$1$comtwiliovideoRoom(list);
        }
    };
    private String sid = "";
    private State state = State.DISCONNECTED;
    private Queue<Pair<Handler, StatsListener>> statsListenersQueue = new ConcurrentLinkedQueue();

    public enum State {
        CONNECTING,
        CONNECTED,
        RECONNECTING,
        DISCONNECTED
    }

    private native long nativeConnect(ConnectOptions connectOptions, Listener listener, StatsListener statsListener, long j, Handler handler);

    private native void nativeDisconnect(long j);

    private native void nativeGetStats(long j);

    private native boolean nativeIsRecording(long j);

    private native void nativeOnNetworkChange(long j, Video.NetworkChangeEvent networkChangeEvent);

    private native void nativeRelease(long j);

    private native void nativeReleaseRoom(long j);

    static {
        try {
            Field declaredField = WebRtcAudioManager.class.getDeclaredField("blacklistDeviceForOpenSLESUsage");
            blacklistDeviceForOpenSLESUsageField = declaredField;
            Field declaredField2 = WebRtcAudioManager.class.getDeclaredField("blacklistDeviceForOpenSLESUsageIsOverridden");
            blacklistDeviceForOpenSLESUsageIsOverriddenField = declaredField2;
            declaredField.setAccessible(true);
            declaredField2.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /* JADX INFO: renamed from: com.twilio.video.Room$1, reason: invalid class name */
    class AnonymousClass1 implements Listener {
        AnonymousClass1() {
        }

        @Override // com.twilio.video.Room.Listener
        public void onConnected(final Room room) {
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m146lambda$onConnected$0$comtwiliovideoRoom$1(room);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onConnected$0$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m146lambda$onConnected$0$comtwiliovideoRoom$1(Room room) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onConnected()");
            Room.this.listener.onConnected(room);
        }

        @Override // com.twilio.video.Room.Listener
        public void onConnectFailure(final Room room, final TwilioException twilioException) {
            Room.this.releaseRoom();
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m145lambda$onConnectFailure$1$comtwiliovideoRoom$1(room, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onConnectFailure$1$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m145lambda$onConnectFailure$1$comtwiliovideoRoom$1(Room room, TwilioException twilioException) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onConnectFailure()");
            Room.this.state = State.DISCONNECTED;
            Room.this.release();
            Room.this.listener.onConnectFailure(room, twilioException);
        }

        @Override // com.twilio.video.Room.Listener
        public void onReconnecting(final Room room, final TwilioException twilioException) {
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m152lambda$onReconnecting$2$comtwiliovideoRoom$1(room, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onReconnecting$2$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m152lambda$onReconnecting$2$comtwiliovideoRoom$1(Room room, TwilioException twilioException) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onReconnecting()");
            Room.this.state = State.RECONNECTING;
            Room.this.listener.onReconnecting(room, twilioException);
        }

        @Override // com.twilio.video.Room.Listener
        public void onReconnected(final Room room) {
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m151lambda$onReconnected$3$comtwiliovideoRoom$1(room);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onReconnected$3$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m151lambda$onReconnected$3$comtwiliovideoRoom$1(Room room) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onReconnected()");
            Room.this.state = State.CONNECTED;
            Room.this.listener.onReconnected(room);
        }

        @Override // com.twilio.video.Room.Listener
        public void onDisconnected(final Room room, final TwilioException twilioException) {
            Room.this.releaseRoom();
            if (Room.this.localParticipant != null) {
                Room.this.localParticipant.release();
            }
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m147lambda$onDisconnected$4$comtwiliovideoRoom$1(room, twilioException);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDisconnected$4$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m147lambda$onDisconnected$4$comtwiliovideoRoom$1(Room room, TwilioException twilioException) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onDisconnected()");
            Room.this.state = State.DISCONNECTED;
            Room.this.release();
            Room.this.listener.onDisconnected(room, twilioException);
        }

        @Override // com.twilio.video.Room.Listener
        public void onParticipantConnected(final Room room, final RemoteParticipant remoteParticipant) {
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m149lambda$onParticipantConnected$5$comtwiliovideoRoom$1(remoteParticipant, room);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onParticipantConnected$5$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m149lambda$onParticipantConnected$5$comtwiliovideoRoom$1(RemoteParticipant remoteParticipant, Room room) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onParticipantConnected()");
            Room.this.participantMap.put(remoteParticipant.getSid(), remoteParticipant);
            Room.this.listener.onParticipantConnected(room, remoteParticipant);
        }

        @Override // com.twilio.video.Room.Listener
        public void onParticipantDisconnected(final Room room, final RemoteParticipant remoteParticipant) {
            remoteParticipant.release();
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m150lambda$onParticipantDisconnected$6$comtwiliovideoRoom$1(remoteParticipant, room);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onParticipantDisconnected$6$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m150lambda$onParticipantDisconnected$6$comtwiliovideoRoom$1(RemoteParticipant remoteParticipant, Room room) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onParticipantDisconnected()");
            Room.this.participantMap.remove(remoteParticipant.getSid());
            Room.this.listener.onParticipantDisconnected(room, remoteParticipant);
        }

        @Override // com.twilio.video.Room.Listener
        public void onDominantSpeakerChanged(final Room room, final RemoteParticipant remoteParticipant) {
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m148lambda$onDominantSpeakerChanged$7$comtwiliovideoRoom$1(remoteParticipant, room);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onDominantSpeakerChanged$7$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m148lambda$onDominantSpeakerChanged$7$comtwiliovideoRoom$1(RemoteParticipant remoteParticipant, Room room) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onDominantSpeakerChanged()");
            Room.this.dominantSpeaker = remoteParticipant;
            Room.this.listener.onDominantSpeakerChanged(room, remoteParticipant);
        }

        @Override // com.twilio.video.Room.Listener
        public void onRecordingStarted(final Room room) {
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m153lambda$onRecordingStarted$8$comtwiliovideoRoom$1(room);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onRecordingStarted$8$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m153lambda$onRecordingStarted$8$comtwiliovideoRoom$1(Room room) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onRecordingStarted()");
            Room.this.listener.onRecordingStarted(room);
        }

        @Override // com.twilio.video.Room.Listener
        public void onRecordingStopped(final Room room) {
            Room.this.handler.post(new Runnable() { // from class: com.twilio.video.Room$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m154lambda$onRecordingStopped$9$comtwiliovideoRoom$1(room);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onRecordingStopped$9$com-twilio-video-Room$1, reason: not valid java name */
        /* synthetic */ void m154lambda$onRecordingStopped$9$comtwiliovideoRoom$1(Room room) {
            ThreadChecker.checkIsValidThread(Room.this.handler);
            Room.logger.d("onRecordingStopped()");
            Room.this.listener.onRecordingStopped(room);
        }
    }

    /* JADX INFO: renamed from: lambda$new$1$com-twilio-video-Room, reason: not valid java name */
    /* synthetic */ void m144lambda$new$1$comtwiliovideoRoom(final List list) {
        final Pair<Handler, StatsListener> pairPoll = this.statsListenersQueue.poll();
        if (pairPoll != null) {
            ((Handler) pairPoll.first).post(new Runnable() { // from class: com.twilio.video.Room$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    ((StatsListener) pairPoll.second).onStats(list);
                }
            });
        }
    }

    Room(Context context, String str, Handler handler, Listener listener) {
        this.context = context;
        this.name = str;
        this.listener = listener;
        this.handler = handler;
        configureOpenSLES();
    }

    public String getName() {
        return this.name;
    }

    public String getSid() {
        return this.sid;
    }

    public String getMediaRegion() {
        return this.mediaRegion;
    }

    public synchronized State getState() {
        return this.state;
    }

    public RemoteParticipant getDominantSpeaker() {
        return this.dominantSpeaker;
    }

    public synchronized boolean isRecording() {
        return this.state == State.CONNECTED && nativeIsRecording(this.nativeRoomDelegate);
    }

    public synchronized List<RemoteParticipant> getRemoteParticipants() {
        return new ArrayList(this.participantMap.values());
    }

    public synchronized LocalParticipant getLocalParticipant() {
        return this.localParticipant;
    }

    public synchronized void getStats(StatsListener statsListener) {
        Preconditions.checkNotNull(statsListener, "StatsListener must not be null");
        if (this.state == State.DISCONNECTED) {
            return;
        }
        this.statsListenersQueue.offer(new Pair<>(Util.createCallbackHandler(), statsListener));
        nativeGetStats(this.nativeRoomDelegate);
    }

    public synchronized void disconnect() {
        if (this.state != State.DISCONNECTED && this.nativeRoomDelegate != 0) {
            LocalParticipant localParticipant = this.localParticipant;
            if (localParticipant != null) {
                localParticipant.release();
            }
            nativeDisconnect(this.nativeRoomDelegate);
        }
    }

    void onNetworkChanged(Video.NetworkChangeEvent networkChangeEvent) {
        long j = this.nativeRoomDelegate;
        if (j != 0) {
            nativeOnNetworkChange(j, networkChangeEvent);
        }
    }

    void connect(ConnectOptions connectOptions) {
        MediaFactory mediaFactory;
        ConnectOptions.checkAudioTracksReleased(connectOptions.getAudioTracks());
        ConnectOptions.checkVideoTracksReleased(connectOptions.getVideoTracks());
        synchronized (this.roomListenerProxy) {
            if (connectOptions.getMediaFactory() == null) {
                mediaFactory = MediaFactory.instance(this, this.context);
            } else {
                mediaFactory = connectOptions.getMediaFactory();
            }
            this.mediaFactory = mediaFactory;
            this.nativeRoomDelegate = nativeConnect(connectOptions, this.roomListenerProxy, this.statsListenerProxy, mediaFactory.getNativeMediaFactoryHandle(), this.handler);
            this.state = State.CONNECTING;
        }
    }

    static void configureOpenSLES() {
        if (openSLESEnabled()) {
            return;
        }
        WebRtcAudioManager.setBlacklistDeviceForOpenSLESUsage(true);
    }

    static boolean openSLESEnabled() {
        try {
            return !((Boolean) blacklistDeviceForOpenSLESUsageField.get(null)).booleanValue() && ((Boolean) blacklistDeviceForOpenSLESUsageIsOverriddenField.get(null)).booleanValue();
        } catch (Exception unused) {
            throw new RuntimeException("Failed to determine if OpenSLES is enabled.");
        }
    }

    private synchronized void setConnected(String str, String str2, LocalParticipant localParticipant, List<RemoteParticipant> list) {
        logger.d("setConnected()");
        this.sid = str;
        if (str2.isEmpty()) {
            str2 = null;
        }
        this.mediaRegion = str2;
        String str3 = this.name;
        if (str3 == null || str3.isEmpty()) {
            this.name = str;
        }
        this.localParticipant = localParticipant;
        for (RemoteParticipant remoteParticipant : list) {
            this.participantMap.put(remoteParticipant.getSid(), remoteParticipant);
        }
        this.state = State.CONNECTED;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void releaseRoom() {
        if (this.nativeRoomDelegate != 0) {
            Iterator<RemoteParticipant> it = this.participantMap.values().iterator();
            while (it.hasNext()) {
                it.next().release();
            }
            nativeReleaseRoom(this.nativeRoomDelegate);
            cleanupStatsListenerQueue();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void release() {
        ThreadChecker.checkIsValidThread(this.handler);
        long j = this.nativeRoomDelegate;
        if (j != 0) {
            nativeRelease(j);
            this.nativeRoomDelegate = 0L;
            this.mediaFactory.release(this);
        }
    }

    private void cleanupStatsListenerQueue() {
        for (final Pair<Handler, StatsListener> pair : this.statsListenersQueue) {
            ((Handler) pair.first).post(new Runnable() { // from class: com.twilio.video.Room$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    ((StatsListener) pair.second).onStats(new ArrayList());
                }
            });
        }
        this.statsListenersQueue.clear();
    }

    public interface Listener {
        void onConnectFailure(Room room, TwilioException twilioException);

        void onConnected(Room room);

        void onDisconnected(Room room, TwilioException twilioException);

        void onDominantSpeakerChanged(Room room, RemoteParticipant remoteParticipant);

        void onParticipantConnected(Room room, RemoteParticipant remoteParticipant);

        void onParticipantDisconnected(Room room, RemoteParticipant remoteParticipant);

        void onReconnected(Room room);

        void onReconnecting(Room room, TwilioException twilioException);

        void onRecordingStarted(Room room);

        void onRecordingStopped(Room room);

        /* JADX INFO: renamed from: com.twilio.video.Room$Listener$-CC, reason: invalid class name */
        public final /* synthetic */ class CC {
        }
    }
}
