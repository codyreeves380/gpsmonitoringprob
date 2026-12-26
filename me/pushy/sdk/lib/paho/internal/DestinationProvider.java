package me.pushy.sdk.lib.paho.internal;

import me.pushy.sdk.lib.paho.MqttTopic;

/* JADX INFO: loaded from: classes2.dex */
public interface DestinationProvider {
    MqttTopic getTopic(String str);
}
