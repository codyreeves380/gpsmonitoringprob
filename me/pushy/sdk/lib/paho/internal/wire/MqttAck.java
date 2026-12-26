package me.pushy.sdk.lib.paho.internal.wire;

/* JADX INFO: loaded from: classes2.dex */
public abstract class MqttAck extends MqttWireMessage {
    @Override // me.pushy.sdk.lib.paho.internal.wire.MqttWireMessage
    protected byte getMessageInfo() {
        return (byte) 0;
    }

    public MqttAck(byte b) {
        super(b);
    }

    @Override // me.pushy.sdk.lib.paho.internal.wire.MqttWireMessage
    public String toString() {
        return super.toString() + " msgId " + this.msgId;
    }
}
