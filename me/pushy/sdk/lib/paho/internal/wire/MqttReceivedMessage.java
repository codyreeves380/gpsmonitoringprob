package me.pushy.sdk.lib.paho.internal.wire;

import me.pushy.sdk.lib.paho.MqttMessage;

/* JADX INFO: loaded from: classes2.dex */
public class MqttReceivedMessage extends MqttMessage {
    public void setMessageId(int i) {
        super.setId(i);
    }

    public int getMessageId() {
        return super.getId();
    }

    @Override // me.pushy.sdk.lib.paho.MqttMessage
    public void setDuplicate(boolean z) {
        super.setDuplicate(z);
    }
}
