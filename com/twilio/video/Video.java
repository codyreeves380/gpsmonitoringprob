package com.twilio.video;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import com.getkeepsafe.relinker.ReLinker;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public abstract class Video {
    private static LogLevel level = LogLevel.OFF;
    private static Map<LogModule, LogLevel> moduleLogLevel = new EnumMap(LogModule.class);
    private static volatile boolean libraryIsLoaded = false;
    private static final Logger logger = Logger.getLogger(Video.class);
    private static final Set<Room> rooms = new HashSet();
    private static NetworkInfo currentNetworkInfo = null;
    private static Context applicationContext = null;
    private static final BroadcastReceiver connectivityChangeReceiver = new BroadcastReceiver() { // from class: com.twilio.video.Video.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equalsIgnoreCase("android.net.conn.CONNECTIVITY_CHANGE")) {
                if (isInitialStickyBroadcast()) {
                    Video.logger.d("Ignoring network event, sticky broadcast");
                    return;
                }
                NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
                NetworkChangeEvent networkChangeEvent = NetworkChangeEvent.CONNECTION_CHANGED;
                if (activeNetworkInfo != null && (Video.currentNetworkInfo == null || Video.currentNetworkInfo.getDetailedState() != activeNetworkInfo.getDetailedState() || Video.currentNetworkInfo.getType() != activeNetworkInfo.getType() || Video.currentNetworkInfo.getSubtype() != activeNetworkInfo.getSubtype())) {
                    if (!activeNetworkInfo.isConnectedOrConnecting()) {
                        networkChangeEvent = NetworkChangeEvent.CONNECTION_LOST;
                    }
                    Video.logger.d("Network event detected: " + networkChangeEvent.name());
                    Video.onNetworkChange(networkChangeEvent);
                } else if (activeNetworkInfo == null) {
                    NetworkChangeEvent networkChangeEvent2 = NetworkChangeEvent.CONNECTION_LOST;
                    Video.logger.d("Network connection lost");
                    Video.onNetworkChange(networkChangeEvent2);
                }
                NetworkInfo unused = Video.currentNetworkInfo = activeNetworkInfo;
            }
        }
    };

    enum NetworkChangeEvent {
        CONNECTION_LOST,
        CONNECTION_CHANGED
    }

    public static String getVersion() {
        return BuildConfig.VERSION_NAME;
    }

    private static native int nativeGetCoreLogLevel();

    private static native void nativeSetCoreLogLevel(int i);

    private static native void nativeSetModuleLevel(int i, int i2);

    public static synchronized Room connect(Context context, ConnectOptions connectOptions, Room.Listener listener) {
        Room room;
        Preconditions.checkNotNull(context, "context must not be null");
        Preconditions.checkNotNull(connectOptions, "connectOptions must not be null");
        Preconditions.checkNotNull(listener, "roomListener must not be null");
        if (applicationContext == null) {
            applicationContext = context.getApplicationContext();
        }
        if (!libraryIsLoaded) {
            ReLinker.loadLibrary(applicationContext, BuildConfig.TWILIO_VIDEO_ANDROID_LIBRARY);
            libraryIsLoaded = true;
            trySetCoreLogLevel(level.ordinal());
            for (LogModule logModule : moduleLogLevel.keySet()) {
                trySetCoreModuleLogLevel(logModule.ordinal(), moduleLogLevel.get(logModule).ordinal());
            }
        }
        Set<Room> set = rooms;
        if (set.isEmpty()) {
            currentNetworkInfo = ((ConnectivityManager) applicationContext.getSystemService("connectivity")).getActiveNetworkInfo();
            registerConnectivityBroadcastReceiver();
        }
        room = new Room(applicationContext, connectOptions.getRoomName(), Util.createCallbackHandler(), roomListenerProxy(listener));
        set.add(room);
        room.connect(connectOptions);
        return room;
    }

    static synchronized void release(Room room) {
        Set<Room> set = rooms;
        set.remove(room);
        if (set.isEmpty()) {
            unregisterConnectivityBroadcastReceiver();
            PlatformInfo.release();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized void onNetworkChange(NetworkChangeEvent networkChangeEvent) {
        Iterator<Room> it = rooms.iterator();
        while (it.hasNext()) {
            it.next().onNetworkChanged(networkChangeEvent);
        }
    }

    private static Room.Listener roomListenerProxy(final Room.Listener listener) {
        return new Room.Listener() { // from class: com.twilio.video.Video.2
            @Override // com.twilio.video.Room.Listener
            public void onConnected(Room room) {
                listener.onConnected(room);
            }

            @Override // com.twilio.video.Room.Listener
            public void onConnectFailure(Room room, TwilioException twilioException) {
                listener.onConnectFailure(room, twilioException);
                Video.release(room);
            }

            @Override // com.twilio.video.Room.Listener
            public void onReconnecting(Room room, TwilioException twilioException) {
                listener.onReconnecting(room, twilioException);
            }

            @Override // com.twilio.video.Room.Listener
            public void onReconnected(Room room) {
                listener.onReconnected(room);
            }

            @Override // com.twilio.video.Room.Listener
            public void onDisconnected(Room room, TwilioException twilioException) {
                listener.onDisconnected(room, twilioException);
                Video.release(room);
            }

            @Override // com.twilio.video.Room.Listener
            public void onParticipantConnected(Room room, RemoteParticipant remoteParticipant) {
                listener.onParticipantConnected(room, remoteParticipant);
            }

            @Override // com.twilio.video.Room.Listener
            public void onParticipantDisconnected(Room room, RemoteParticipant remoteParticipant) {
                listener.onParticipantDisconnected(room, remoteParticipant);
            }

            @Override // com.twilio.video.Room.Listener
            public void onDominantSpeakerChanged(Room room, RemoteParticipant remoteParticipant) {
                listener.onDominantSpeakerChanged(room, remoteParticipant);
            }

            @Override // com.twilio.video.Room.Listener
            public void onRecordingStarted(Room room) {
                listener.onRecordingStarted(room);
            }

            @Override // com.twilio.video.Room.Listener
            public void onRecordingStopped(Room room) {
                listener.onRecordingStopped(room);
            }
        };
    }

    public static LogLevel getLogLevel() {
        return LogLevel.values()[tryGetCoreLogLevel()];
    }

    public static void setLogLevel(LogLevel logLevel) {
        Preconditions.checkNotNull(logLevel, "LogLevel should not be null");
        setSDKLogLevel(logLevel);
        trySetCoreLogLevel(logLevel.ordinal());
        level = logLevel;
    }

    public static void setModuleLogLevel(LogModule logModule, LogLevel logLevel) {
        Preconditions.checkNotNull(logModule, "LogModule should not be null");
        Preconditions.checkNotNull(logLevel, "LogLevel should not be null");
        if (logModule == LogModule.PLATFORM) {
            setSDKLogLevel(logLevel);
        }
        trySetCoreModuleLogLevel(logModule.ordinal(), logLevel.ordinal());
        moduleLogLevel.put(logModule, logLevel);
    }

    /* JADX INFO: renamed from: com.twilio.video.Video$3, reason: invalid class name */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$twilio$video$LogLevel;

        static {
            int[] iArr = new int[LogLevel.values().length];
            $SwitchMap$com$twilio$video$LogLevel = iArr;
            try {
                iArr[LogLevel.OFF.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$twilio$video$LogLevel[LogLevel.FATAL.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$twilio$video$LogLevel[LogLevel.ERROR.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$twilio$video$LogLevel[LogLevel.WARNING.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$twilio$video$LogLevel[LogLevel.INFO.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$twilio$video$LogLevel[LogLevel.DEBUG.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$twilio$video$LogLevel[LogLevel.TRACE.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$twilio$video$LogLevel[LogLevel.ALL.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    private static void setSDKLogLevel(LogLevel logLevel) {
        switch (AnonymousClass3.$SwitchMap$com$twilio$video$LogLevel[logLevel.ordinal()]) {
            case 1:
                Logger.setLogLevel(7);
                break;
            case 2:
                Logger.setLogLevel(6);
                break;
            case 3:
                Logger.setLogLevel(6);
                break;
            case 4:
                Logger.setLogLevel(5);
                break;
            case 5:
                Logger.setLogLevel(4);
                break;
            case 6:
                Logger.setLogLevel(3);
                break;
            case 7:
                Logger.setLogLevel(2);
                break;
            case 8:
                Logger.setLogLevel(2);
                break;
            default:
                Logger.setLogLevel(7);
                break;
        }
    }

    private static void trySetCoreLogLevel(int i) {
        if (libraryIsLoaded) {
            nativeSetCoreLogLevel(i);
        }
    }

    private static int tryGetCoreLogLevel() {
        return libraryIsLoaded ? nativeGetCoreLogLevel() : level.ordinal();
    }

    private static void trySetCoreModuleLogLevel(int i, int i2) {
        if (libraryIsLoaded) {
            nativeSetModuleLevel(i, i2);
        }
    }

    private static void registerConnectivityBroadcastReceiver() {
        Context context = applicationContext;
        if (context != null) {
            context.registerReceiver(connectivityChangeReceiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
        }
    }

    private static void unregisterConnectivityBroadcastReceiver() {
        Context context = applicationContext;
        if (context != null) {
            context.unregisterReceiver(connectivityChangeReceiver);
        }
    }
}
