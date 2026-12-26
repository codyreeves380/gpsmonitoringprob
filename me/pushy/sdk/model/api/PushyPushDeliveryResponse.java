package me.pushy.sdk.model.api;

import me.pushy.sdk.lib.jackson.annotation.JsonProperty;

/* JADX INFO: loaded from: classes2.dex */
public class PushyPushDeliveryResponse {

    @JsonProperty("error")
    public String error;

    @JsonProperty("success")
    public boolean success;
}
