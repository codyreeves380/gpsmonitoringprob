package me.pushy.sdk.model.api;

import me.pushy.sdk.lib.jackson.annotation.JsonProperty;

/* JADX INFO: loaded from: classes2.dex */
public class PushyRegistrationResponse {

    @JsonProperty("auth")
    public String auth;

    @JsonProperty("error")
    public String error;

    @JsonProperty("token")
    public String token;
}
