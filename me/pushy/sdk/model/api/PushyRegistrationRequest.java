package me.pushy.sdk.model.api;

import me.pushy.sdk.config.PushySDK;

/* JADX INFO: loaded from: classes2.dex */
public class PushyRegistrationRequest {
    public String androidId;
    public String app;
    public String appId;
    public int sdk = PushySDK.VERSION_CODE;
    public String platform = PushySDK.PLATFORM_CODE;
}
