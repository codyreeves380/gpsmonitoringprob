package me.pushy.sdk.lib.paho;

/* JADX INFO: loaded from: classes2.dex */
public interface IMqttActionListener {
    void onFailure(IMqttToken iMqttToken, Throwable th);

    void onSuccess(IMqttToken iMqttToken);
}
