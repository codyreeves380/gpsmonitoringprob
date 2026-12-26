package me.pushy.sdk.lib.paho.internal.wire;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import me.pushy.sdk.lib.paho.MqttException;

/* JADX INFO: loaded from: classes2.dex */
public class MqttUnsubAck extends MqttAck {
    @Override // me.pushy.sdk.lib.paho.internal.wire.MqttWireMessage
    protected byte[] getVariableHeader() throws MqttException {
        return new byte[0];
    }

    public MqttUnsubAck(byte b, byte[] bArr) throws IOException {
        super(MqttWireMessage.MESSAGE_TYPE_UNSUBACK);
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(bArr));
        this.msgId = dataInputStream.readUnsignedShort();
        dataInputStream.close();
    }
}
