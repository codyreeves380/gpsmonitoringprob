package com.twilio.video;

import android.os.Handler;
import java.nio.ByteBuffer;

/* JADX INFO: loaded from: classes.dex */
public class RemoteDataTrack extends DataTrack {
    private static final Logger logger = Logger.getLogger(RemoteDataTrack.class);
    private final Listener dataTrackListenerProxy;
    private Handler handler;
    private Listener listener;
    private long nativeRemoteDataTrackContext;
    private final String sid;

    public interface Listener {
        void onMessage(RemoteDataTrack remoteDataTrack, String str);

        void onMessage(RemoteDataTrack remoteDataTrack, ByteBuffer byteBuffer);
    }

    private native void nativeRelease(long j);

    /* JADX INFO: renamed from: com.twilio.video.RemoteDataTrack$1, reason: invalid class name */
    class AnonymousClass1 implements Listener {
        AnonymousClass1() {
        }

        @Override // com.twilio.video.RemoteDataTrack.Listener
        public void onMessage(final RemoteDataTrack remoteDataTrack, final ByteBuffer byteBuffer) {
            checkCallback(byteBuffer, "onMessage(ByteBuffer)");
            synchronized (RemoteDataTrack.this) {
                if (RemoteDataTrack.this.handler != null) {
                    RemoteDataTrack.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteDataTrack$1$$ExternalSyntheticLambda1
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.m117lambda$onMessage$0$comtwiliovideoRemoteDataTrack$1(remoteDataTrack, byteBuffer);
                        }
                    });
                }
            }
        }

        /* JADX INFO: renamed from: lambda$onMessage$0$com-twilio-video-RemoteDataTrack$1, reason: not valid java name */
        /* synthetic */ void m117lambda$onMessage$0$comtwiliovideoRemoteDataTrack$1(RemoteDataTrack remoteDataTrack, ByteBuffer byteBuffer) {
            synchronized (RemoteDataTrack.this) {
                RemoteDataTrack.logger.d("onMessage(ByteBuffer)");
                if (RemoteDataTrack.this.listener != null) {
                    RemoteDataTrack.this.listener.onMessage(remoteDataTrack, byteBuffer);
                }
            }
        }

        @Override // com.twilio.video.RemoteDataTrack.Listener
        public void onMessage(final RemoteDataTrack remoteDataTrack, final String str) {
            checkCallback(str, "onMessage(String)");
            synchronized (RemoteDataTrack.this) {
                if (RemoteDataTrack.this.handler != null) {
                    RemoteDataTrack.this.handler.post(new Runnable() { // from class: com.twilio.video.RemoteDataTrack$1$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.m118lambda$onMessage$1$comtwiliovideoRemoteDataTrack$1(remoteDataTrack, str);
                        }
                    });
                }
            }
        }

        /* JADX INFO: renamed from: lambda$onMessage$1$com-twilio-video-RemoteDataTrack$1, reason: not valid java name */
        /* synthetic */ void m118lambda$onMessage$1$comtwiliovideoRemoteDataTrack$1(RemoteDataTrack remoteDataTrack, String str) {
            synchronized (RemoteDataTrack.this) {
                RemoteDataTrack.logger.d("onMessage(String)");
                if (RemoteDataTrack.this.listener != null) {
                    RemoteDataTrack.this.listener.onMessage(remoteDataTrack, str);
                }
            }
        }

        private void checkCallback(Object obj, String str) {
            Preconditions.checkNotNull(obj, "Received null message in %s", str);
        }
    }

    public String getSid() {
        return this.sid;
    }

    public synchronized void setListener(Listener listener) {
        Handler handlerCreateCallbackHandler;
        if (listener != null) {
            try {
                handlerCreateCallbackHandler = Util.createCallbackHandler();
            } catch (Throwable th) {
                throw th;
            }
        } else {
            handlerCreateCallbackHandler = null;
        }
        this.handler = handlerCreateCallbackHandler;
        this.listener = listener;
    }

    RemoteDataTrack(boolean z, boolean z2, boolean z3, int i, int i2, String str, String str2, long j) {
        super(z, z2, z3, i, i2, str2);
        this.dataTrackListenerProxy = new AnonymousClass1();
        this.sid = str;
        this.nativeRemoteDataTrackContext = j;
    }

    synchronized void release() {
        if (!isReleased()) {
            nativeRelease(this.nativeRemoteDataTrackContext);
            this.nativeRemoteDataTrackContext = 0L;
        }
    }

    boolean isReleased() {
        return this.nativeRemoteDataTrackContext == 0;
    }
}
