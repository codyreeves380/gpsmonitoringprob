package me.pushy.sdk.services;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import androidx.core.app.NotificationCompat;
import com.twilio.video.TestUtils;
import me.pushy.sdk.config.PushyMQTT;
import me.pushy.sdk.config.PushyPreferenceKeys;
import me.pushy.sdk.lib.paho.MqttSecurityException;
import me.pushy.sdk.util.PushyAuthentication;
import me.pushy.sdk.util.PushyLogger;
import me.pushy.sdk.util.PushyMqttConnection;
import me.pushy.sdk.util.PushyNetworking;
import me.pushy.sdk.util.PushyPreferences;
import me.pushy.sdk.util.exceptions.PushyFatalException;

/* JADX INFO: loaded from: classes2.dex */
public class PushySocketService extends Service {
    public static final String ACTION_KEEP_ALIVE = "Pushy.KEEP_ALIVE";
    public static final String ACTION_RECONNECT = "Pushy.RECONNECT";
    public static final String ACTION_START = "Pushy.START";
    private static Notification mForegroundNotification;
    private static PushyMqttConnection mSocket;
    private AlarmManager mAlarmManager;
    private ConnectivityManager mConnectivityManager;
    private boolean mIsDestroyed;
    private WifiManager mWifiManager;
    private long mRetryInterval = 500;
    private BroadcastReceiver mConnectivityListener = new BroadcastReceiver() { // from class: me.pushy.sdk.services.PushySocketService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (PushyNetworking.isNetworkAvailable(PushySocketService.this.mConnectivityManager)) {
                if (PushySocketService.mSocket.isConnected() || PushySocketService.mSocket.isConnecting()) {
                    if (PushySocketService.mSocket.isConnected() && !PushySocketService.mSocket.isConnecting() && PushyNetworking.getConnectedNetwork(PushySocketService.this.mConnectivityManager) == 1 && PushySocketService.mSocket.getNetwork() == 0) {
                        PushySocketService.this.new ReconnectWifiAsync().execute(new Integer[0]);
                        return;
                    }
                    return;
                }
                PushySocketService.this.reconnectAsync();
                return;
            }
            PushyLogger.d("Internet disconnected");
            PushySocketService.this.cancelReconnect();
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        PushyLogger.d("Creating service");
        this.mWifiManager = (WifiManager) getApplicationContext().getSystemService("wifi");
        this.mAlarmManager = (AlarmManager) getApplicationContext().getSystemService(NotificationCompat.CATEGORY_ALARM);
        ConnectivityManager connectivityManager = (ConnectivityManager) getApplicationContext().getSystemService("connectivity");
        this.mConnectivityManager = connectivityManager;
        mSocket = new PushyMqttConnection(this, this.mWifiManager, connectivityManager, new ConnectionLostRunnable());
        handleCrashedService();
        start();
        registerReceiver(this.mConnectivityListener, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
        if (isForegroundServiceEnabled()) {
            startForeground(PushyMQTT.FOREGROUND_NOTIFICATION_ID, mForegroundNotification);
        }
    }

    public class ConnectionLostRunnable implements Runnable {
        public ConnectionLostRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            PushySocketService.this.reconnectAsync();
        }
    }

    public static boolean isConnected() {
        PushyMqttConnection pushyMqttConnection = mSocket;
        return pushyMqttConnection != null && pushyMqttConnection.isConnected();
    }

    public static void setForegroundNotification(Notification notification) {
        mForegroundNotification = notification;
    }

    public static boolean isForegroundServiceEnabled() {
        return mForegroundNotification != null;
    }

    @Override // android.app.Service
    public void onTaskRemoved(Intent intent) {
        PushyLogger.d("Task removed, attempting restart in 3 seconds");
        Intent intent2 = new Intent(getApplicationContext(), getClass());
        intent2.setPackage(getPackageName());
        this.mAlarmManager.set(3, SystemClock.elapsedRealtime() + TestUtils.THREE_SECONDS, PendingIntent.getService(getApplicationContext(), 1, intent2, 1140850688));
    }

    private void handleCrashedService() {
        stopKeepAliveTimerAndWifiLock();
        cancelReconnect();
    }

    @Override // android.app.Service
    public void onDestroy() {
        PushyLogger.d("Service destroyed");
        this.mIsDestroyed = true;
        stop();
        if (isForegroundServiceEnabled()) {
            stopForeground(true);
        }
        super.onDestroy();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent == null || intent.getAction() == null || intent.getAction().equals(ACTION_START)) {
            start();
        } else if (intent.getAction().equals(ACTION_KEEP_ALIVE)) {
            sendKeepAlive();
        } else if (intent.getAction().equals(ACTION_RECONNECT)) {
            reconnectAsync();
        }
        if (!isForegroundServiceEnabled()) {
            return 1;
        }
        startForeground(PushyMQTT.FOREGROUND_NOTIFICATION_ID, mForegroundNotification);
        return 1;
    }

    private void start() {
        if (!PushyNetworking.isNetworkAvailable(this.mConnectivityManager) || mSocket.isConnecting() || mSocket.isConnected()) {
            return;
        }
        new ConnectAsync().execute(new Integer[0]);
    }

    private void stop() {
        cancelReconnect();
        stopKeepAliveTimerAndWifiLock();
        unregisterReceiver(this.mConnectivityListener);
        mSocket.disconnectExistingClientAsync();
    }

    private void sendKeepAlive() {
        if (mSocket.isConnected()) {
            new SendKeepAliveAsync().execute(new Integer[0]);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startKeepAliveTimerAndWifiLock() {
        long keepAliveInterval = PushyMqttConnection.getKeepAliveInterval(this) * 1000;
        this.mAlarmManager.setRepeating(0, System.currentTimeMillis() + keepAliveInterval, keepAliveInterval, getAlarmPendingIntent(ACTION_KEEP_ALIVE));
        mSocket.acquireWifiLock();
    }

    PendingIntent getAlarmPendingIntent(String str) {
        Intent intent = new Intent();
        intent.setClass(this, PushySocketService.class);
        intent.setAction(str);
        return PendingIntent.getService(this, 0, intent, 67108864);
    }

    private void stopKeepAliveTimerAndWifiLock() {
        this.mAlarmManager.cancel(getAlarmPendingIntent(ACTION_KEEP_ALIVE));
        mSocket.releaseWifiLock();
    }

    public void scheduleReconnect() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = this.mRetryInterval;
        if (j < PushyMQTT.MAXIMUM_RETRY_INTERVAL) {
            this.mRetryInterval = Math.min(j * 2, PushyMQTT.MAXIMUM_RETRY_INTERVAL);
        }
        PushyLogger.d("Reconnecting in " + this.mRetryInterval + "ms.");
        this.mAlarmManager.set(0, jCurrentTimeMillis + this.mRetryInterval, getAlarmPendingIntent(ACTION_RECONNECT));
    }

    public void cancelReconnect() {
        this.mAlarmManager.cancel(getAlarmPendingIntent(ACTION_RECONNECT));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reconnectAsync() {
        if (this.mIsDestroyed) {
            PushyLogger.d("Not reconnecting (service destroyed)");
            return;
        }
        if (!PushyNetworking.isNetworkAvailable(this.mConnectivityManager)) {
            PushyLogger.d("Not reconnecting (network not available)");
            return;
        }
        if (mSocket.isConnecting()) {
            PushyLogger.d("Already reconnecting");
            return;
        }
        mSocket.disconnectExistingClientAsync();
        stopKeepAliveTimerAndWifiLock();
        PushyLogger.d("Reconnecting...");
        new ConnectAsync().execute(new Integer[0]);
    }

    public class ReconnectWifiAsync extends AsyncTask<Integer, String, Integer> {
        public ReconnectWifiAsync() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Integer doInBackground(Integer... numArr) {
            if (PushySocketService.mSocket.isConnected()) {
                PushyLogger.d("Reconnecting due to connectivity switch to Wi-Fi from cellular");
                PushySocketService.mSocket.disconnectExistingClientSync();
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: me.pushy.sdk.services.PushySocketService.ReconnectWifiAsync.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (PushySocketService.mSocket.isConnected() || PushySocketService.mSocket.isConnecting()) {
                            return;
                        }
                        PushySocketService.this.reconnectAsync();
                    }
                }, 5000L);
                return 0;
            }
            return 0;
        }
    }

    public class ConnectAsync extends AsyncTask<Integer, String, Integer> {
        public ConnectAsync() {
            PushySocketService.mSocket.setConnecting(true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Integer doInBackground(Integer... numArr) {
            if (!PushyPreferences.getBoolean(PushyPreferenceKeys.NOTIFICATIONS_ENABLED, true, PushySocketService.this.getApplicationContext())) {
                PushyLogger.d("Notifications have been disabled by the app");
                PushySocketService.this.cancelReconnect();
                PushySocketService.this.stopSelf();
                return 0;
            }
            if (PushySocketService.mSocket.isConnected()) {
                PushyLogger.e("Trying to re-connect an already connected socket which would have caused an infinite loop");
                return 0;
            }
            PushyLogger.d("Connecting...");
            try {
                try {
                    PushySocketService.mSocket.connect();
                    if (PushySocketService.this.mIsDestroyed) {
                        PushySocketService.mSocket.disconnectExistingClientSync();
                        PushyLogger.d("Service destroyed, aborting connection");
                        return 0;
                    }
                    PushySocketService.this.mRetryInterval = 500L;
                    PushySocketService.this.startKeepAliveTimerAndWifiLock();
                    PushyLogger.d("Connected successfully (sending keep alive every " + PushyMqttConnection.getKeepAliveInterval(PushySocketService.this) + " seconds)");
                    return 0;
                } catch (Exception e) {
                    PushyLogger.d("Connect exception: " + e.toString(), e);
                    PushySocketService.mSocket.disconnectExistingClientSync();
                    if (e.getClass() == PushyFatalException.class) {
                        PushyLogger.d("Fatal error encountered, stopping service");
                        PushySocketService.this.stopSelf();
                        PushySocketService.mSocket.setConnecting(false);
                        return 0;
                    }
                    if (e.getClass() == MqttSecurityException.class && ((MqttSecurityException) e).getReasonCode() == 5) {
                        PushyLogger.d("MQTT connect returned error code 5, clearing the device credentials");
                        PushyAuthentication.clearDeviceCredentials(PushySocketService.this);
                        PushySocketService.this.stopSelf();
                        PushySocketService.mSocket.setConnecting(false);
                        return 0;
                    }
                    if (PushyNetworking.isNetworkAvailable(PushySocketService.this.mConnectivityManager)) {
                        PushySocketService.this.scheduleReconnect();
                    }
                }
            } finally {
                PushySocketService.mSocket.setConnecting(false);
            }
        }
    }

    public class SendKeepAliveAsync extends AsyncTask<Integer, String, Integer> {
        public SendKeepAliveAsync() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Integer doInBackground(Integer... numArr) {
            if (!PushySocketService.mSocket.isConnected()) {
                return 0;
            }
            PushyLogger.d("Sending keep alive");
            try {
                PushySocketService.mSocket.sendKeepAlive();
                PushyMqttConnection unused = PushySocketService.mSocket;
                PushyMqttConnection.onKeepAliveSuccess(PushySocketService.this);
            } catch (Exception e) {
                PushyLogger.d("Keep alive error: " + e.toString(), e);
                PushyMqttConnection unused2 = PushySocketService.mSocket;
                PushyMqttConnection.onKeepAliveFailed(PushySocketService.this);
                PushySocketService.mSocket.setConnecting(false);
                PushySocketService.mSocket.disconnectExistingClientSync();
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: me.pushy.sdk.services.PushySocketService.SendKeepAliveAsync.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (PushySocketService.mSocket.isConnected() || PushySocketService.mSocket.isConnecting()) {
                            return;
                        }
                        PushySocketService.this.reconnectAsync();
                    }
                }, 5000L);
            }
            return 0;
        }
    }
}
