package me.pushy.sdk.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Handler;
import android.provider.Settings;
import com.twilio.video.TestUtils;
import java.util.Map;
import me.pushy.sdk.config.PushyLogging;
import me.pushy.sdk.config.PushyMQTT;
import me.pushy.sdk.config.PushyPreferenceKeys;
import me.pushy.sdk.lib.paho.IMqttDeliveryToken;
import me.pushy.sdk.lib.paho.MqttCallback;
import me.pushy.sdk.lib.paho.MqttClient;
import me.pushy.sdk.lib.paho.MqttConnectOptions;
import me.pushy.sdk.lib.paho.MqttException;
import me.pushy.sdk.lib.paho.MqttMessage;
import me.pushy.sdk.lib.paho.persist.MemoryPersistence;
import me.pushy.sdk.model.PushyDeviceCredentials;
import me.pushy.sdk.util.exceptions.PushyDateTime;
import me.pushy.sdk.util.exceptions.PushyFatalException;
import org.apache.http.conn.ssl.StrictHostnameVerifier;

/* JADX INFO: loaded from: classes2.dex */
public class PushyMqttConnection implements MqttCallback {
    MqttClient mClient;
    Runnable mConnectionLostRunnable;
    ConnectivityManager mConnectivityManager;
    Context mContext;
    boolean mIsConnecting;
    Handler mMainHandler;
    int mNetwork;
    WifiManager mWifiManager;
    WifiManager.WifiLock mWifiWakeLock;

    @Override // me.pushy.sdk.lib.paho.MqttCallback
    public void deliveryComplete(IMqttDeliveryToken iMqttDeliveryToken) {
    }

    public PushyMqttConnection(Context context, WifiManager wifiManager, ConnectivityManager connectivityManager, Runnable runnable) {
        this.mContext = context;
        this.mWifiManager = wifiManager;
        this.mConnectivityManager = connectivityManager;
        this.mConnectionLostRunnable = runnable;
        this.mMainHandler = new Handler(context.getMainLooper());
    }

    public static int getKeepAliveInterval(Context context) {
        int i = PushyPreferences.getInt(PushyPreferenceKeys.VARIABLE_KEEPALIVE_INTERVAL, 0, context);
        if (i > 0) {
            PushyLogger.d("Variable keep alive enabled (every " + i + " seconds)");
            return i;
        }
        return PushyPreferences.getInt(PushyPreferenceKeys.KEEPALIVE_INTERVAL, PushyMQTT.MQTT_DEFAULT_KEEP_ALIVE, context);
    }

    public void releaseWifiLock() {
        WifiManager.WifiLock wifiLock = this.mWifiWakeLock;
        if (wifiLock == null) {
            return;
        }
        try {
            wifiLock.release();
            this.mWifiWakeLock = null;
            PushyLogger.d("Wi-Fi lock released");
        } catch (Exception unused) {
            PushyLogger.d("Wi-Fi lock release failed");
        }
    }

    public void acquireWifiLock() {
        if (this.mWifiWakeLock == null && getNetwork() == 1) {
            if (PushyPreferences.getBoolean(PushyPreferenceKeys.WIFI_POLICY_COMPLIANCE, false, this.mContext) && Settings.System.getInt(this.mContext.getContentResolver(), "wifi_sleep_policy", 2) != 2) {
                PushyLogger.d("Complying with device Wi-Fi sleep policy");
                return;
            }
            WifiManager.WifiLock wifiLockCreateWifiLock = this.mWifiManager.createWifiLock(1, PushyLogging.TAG);
            this.mWifiWakeLock = wifiLockCreateWifiLock;
            wifiLockCreateWifiLock.acquire();
            PushyLogger.d("Wi-Fi lock acquired");
        }
    }

    public void connect() throws Exception {
        disconnectExistingClientSync();
        String mQTTEndpoint = PushyEndpoints.getMQTTEndpoint(this.mContext);
        PushyDeviceCredentials deviceCredentials = PushyAuthentication.getDeviceCredentials(this.mContext);
        if (deviceCredentials == null) {
            throw new PushyFatalException("The device is not registered.");
        }
        PushyLogger.d("Broker: " + mQTTEndpoint);
        PushyLogger.d("Device Token: " + deviceCredentials.token);
        PushyLogger.d("Device Auth Key: " + deviceCredentials.authKey.substring(0, 45) + "... [truncated]");
        MqttClient mqttClient = new MqttClient(mQTTEndpoint, deviceCredentials.token, new MemoryPersistence());
        this.mClient = mqttClient;
        mqttClient.setCallback(this);
        this.mClient.setTimeToWait(PushyMQTT.MQTT_ACK_TIMEOUT);
        this.mNetwork = PushyNetworking.getConnectedNetwork(this.mConnectivityManager);
        MqttConnectOptions mqttConnectOptions = new MqttConnectOptions();
        mqttConnectOptions.setUserName(deviceCredentials.token);
        mqttConnectOptions.setPassword(deviceCredentials.authKey.toCharArray());
        mqttConnectOptions.setAutomaticReconnect(false);
        if (PushyEnterprise.isConfigured(this.mContext) && PushyCertificateManager.isConfigured(this.mContext)) {
            mqttConnectOptions.setSocketFactory(PushyCertificateManager.getEnterpriseSslSocketFactory(this.mContext));
        }
        mqttConnectOptions.setSSLHostnameVerifier(new StrictHostnameVerifier());
        mqttConnectOptions.setCleanSession(false);
        mqttConnectOptions.setConnectionTimeout(PushyMQTT.MQTT_CONNECT_TIMEOUT);
        mqttConnectOptions.setKeepAliveInterval(getKeepAliveInterval(this.mContext));
        this.mClient.connect(mqttConnectOptions);
        subscribeToTopic(this.mClient.getClientId());
    }

    private void subscribeToTopic(String str) throws Exception {
        this.mClient.subscribe(str, PushyMQTT.MQTT_QUALITY_OF_SERVICE);
    }

    private void publish(String str, String str2) throws Exception {
        MqttClient mqttClient = this.mClient;
        if (mqttClient == null || !mqttClient.isConnected()) {
            throw new Exception("Publish failed: not connected");
        }
        this.mClient.publish(str, str2.getBytes(), PushyMQTT.MQTT_QUALITY_OF_SERVICE, PushyMQTT.MQTT_RETAINED_PUBLISH);
    }

    public void sendKeepAlive() throws Exception {
        publish("keepalive", this.mClient.getClientId());
    }

    public void disconnectExistingClientAsync() {
        if (this.mClient == null) {
            return;
        }
        AsyncTask.execute(new Runnable() { // from class: me.pushy.sdk.util.PushyMqttConnection.1
            @Override // java.lang.Runnable
            public void run() {
                PushyMqttConnection.this.disconnectExistingClientSync();
            }
        });
    }

    public void disconnectExistingClientSync() {
        MqttClient mqttClient = this.mClient;
        if (mqttClient == null) {
            return;
        }
        try {
            mqttClient.disconnectForcibly(TestUtils.TWO_SECONDS, TestUtils.TWO_SECONDS);
            this.mClient.close();
        } catch (MqttException unused) {
        }
    }

    public boolean isConnected() {
        MqttClient mqttClient = this.mClient;
        return mqttClient != null && mqttClient.isConnected();
    }

    @Override // me.pushy.sdk.lib.paho.MqttCallback
    public void connectionLost(Throwable th) {
        PushyLogger.d("Connection lost");
        disconnectExistingClientSync();
        Runnable runnable = this.mConnectionLostRunnable;
        if (runnable != null) {
            this.mMainHandler.post(runnable);
        }
    }

    @Override // me.pushy.sdk.lib.paho.MqttCallback
    public void messageArrived(String str, MqttMessage mqttMessage) throws Exception {
        try {
            String str2 = new String(mqttMessage.getPayload());
            Map map = (Map) PushySingleton.getJackson().readValue(str2, Map.class);
            PushyLogger.d("Received push for package " + this.mContext.getPackageName() + "\n" + map);
            PushyBroadcastManager.publishNotification(this.mContext, map, str2);
        } catch (Exception e) {
            PushyLogger.e("Publishing notification failed: " + e.getMessage(), e);
        }
    }

    public int getNetwork() {
        return this.mNetwork;
    }

    public boolean isConnecting() {
        return this.mIsConnecting;
    }

    public void setConnecting(boolean z) {
        this.mIsConnecting = z;
    }

    public static void onKeepAliveFailed(Context context) {
        int i = PushyPreferences.getInt(PushyPreferenceKeys.KEEPALIVE_INTERVAL, 0, context);
        if (i <= PushyMQTT.MQTT_DEFAULT_KEEP_ALIVE) {
            return;
        }
        int i2 = PushyPreferences.getInt(PushyPreferenceKeys.FAILED_KEEPALIVE_ATTEMPTS, 0, context) + 1;
        PushyPreferences.saveInt(PushyPreferenceKeys.FAILED_KEEPALIVE_ATTEMPTS, i2, context);
        PushyLogger.d("Keep alive failed for " + i2 + " time(s) in a row");
        if (i2 >= PushyMQTT.MQTT_MAX_FAILED_KEEPALIVE_ATTEMPTS) {
            int iRound = (int) Math.round(((double) PushyPreferences.getInt(PushyPreferenceKeys.VARIABLE_KEEPALIVE_INTERVAL, i, context)) * (1.0d - PushyMQTT.MQTT_VARIABLE_KEEPALIVE_REDUCTION_PERCENT));
            if (iRound < PushyMQTT.MQTT_DEFAULT_KEEP_ALIVE) {
                iRound = PushyMQTT.MQTT_DEFAULT_KEEP_ALIVE;
            }
            PushyPreferences.saveInt(PushyPreferenceKeys.VARIABLE_KEEPALIVE_INTERVAL, iRound, context);
            PushyPreferences.saveLong(PushyPreferenceKeys.VARIABLE_KEEPALIVE_START_TIME, PushyDateTime.getCurrentTimestamp(), context);
        }
    }

    public static void onKeepAliveSuccess(Context context) {
        if (PushyPreferences.getInt(PushyPreferenceKeys.FAILED_KEEPALIVE_ATTEMPTS, 0, context) == 0) {
            return;
        }
        PushyPreferences.saveInt(PushyPreferenceKeys.FAILED_KEEPALIVE_ATTEMPTS, 0, context);
        if (PushyPreferences.getInt(PushyPreferenceKeys.VARIABLE_KEEPALIVE_INTERVAL, 0, context) > 0) {
            if (PushyPreferences.getLong(PushyPreferenceKeys.VARIABLE_KEEPALIVE_START_TIME, 0L, context) < PushyDateTime.getCurrentTimestamp() - ((long) (PushyMQTT.MQTT_RESET_VARIABLE_KEEPALIVE_DAYS * 86400))) {
                PushyPreferences.saveInt(PushyPreferenceKeys.VARIABLE_KEEPALIVE_INTERVAL, 0, context);
                PushyPreferences.saveLong(PushyPreferenceKeys.VARIABLE_KEEPALIVE_START_TIME, 0L, context);
            }
        }
    }
}
