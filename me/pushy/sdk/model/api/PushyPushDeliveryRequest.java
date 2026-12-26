package me.pushy.sdk.model.api;

import me.pushy.sdk.model.PushyDeviceCredentials;

/* JADX INFO: loaded from: classes2.dex */
public class PushyPushDeliveryRequest {
    public String auth;
    public String token;

    public PushyPushDeliveryRequest(PushyDeviceCredentials pushyDeviceCredentials) {
        this.auth = pushyDeviceCredentials.authKey;
        this.token = pushyDeviceCredentials.token;
    }
}
