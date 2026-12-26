package me.pushy.sdk.lib.paho;

import java.util.Timer;
import java.util.TimerTask;
import me.pushy.sdk.lib.paho.internal.ClientComms;
import me.pushy.sdk.lib.paho.logging.Logger;
import me.pushy.sdk.lib.paho.logging.LoggerFactory;

/* JADX INFO: loaded from: classes2.dex */
public class TimerPingSender implements MqttPingSender {
    private static final String CLASS_NAME = "me.pushy.sdk.lib.paho.TimerPingSender";
    private static final Logger log = LoggerFactory.getLogger(LoggerFactory.MQTT_CLIENT_MSG_CAT, TimerPingSender.class.getName());
    private ClientComms comms;
    private Timer timer;

    @Override // me.pushy.sdk.lib.paho.MqttPingSender
    public void schedule(long j) {
    }

    @Override // me.pushy.sdk.lib.paho.MqttPingSender
    public void init(ClientComms clientComms) {
        if (clientComms == null) {
            throw new IllegalArgumentException("ClientComms cannot be null.");
        }
        this.comms = clientComms;
    }

    @Override // me.pushy.sdk.lib.paho.MqttPingSender
    public void start() {
        log.fine(CLASS_NAME, "start", "659", new Object[]{this.comms.getClient().getClientId()});
    }

    @Override // me.pushy.sdk.lib.paho.MqttPingSender
    public void stop() {
        log.fine(CLASS_NAME, "stop", "661", null);
    }

    private class PingTask extends TimerTask {
        private static final String methodName = "PingTask.run";

        private PingTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            TimerPingSender.log.fine(TimerPingSender.CLASS_NAME, methodName, "660", new Object[]{new Long(System.currentTimeMillis())});
            TimerPingSender.this.comms.checkForActivity();
        }
    }
}
