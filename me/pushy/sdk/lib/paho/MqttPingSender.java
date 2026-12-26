package me.pushy.sdk.lib.paho;

import me.pushy.sdk.lib.paho.internal.ClientComms;

/* JADX INFO: loaded from: classes2.dex */
public interface MqttPingSender {
    void init(ClientComms clientComms);

    void schedule(long j);

    void start();

    void stop();
}
