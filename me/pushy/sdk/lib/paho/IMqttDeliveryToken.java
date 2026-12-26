package me.pushy.sdk.lib.paho;

/* JADX INFO: loaded from: classes2.dex */
public interface IMqttDeliveryToken extends IMqttToken {
    MqttMessage getMessage() throws MqttException;
}
