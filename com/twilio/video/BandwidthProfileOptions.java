package com.twilio.video;

/* JADX INFO: loaded from: classes.dex */
public class BandwidthProfileOptions {
    private final VideoBandwidthProfileOptions videoBandwidthProfileOptions;

    public BandwidthProfileOptions() {
        this.videoBandwidthProfileOptions = new VideoBandwidthProfileOptions.Builder().build();
    }

    public BandwidthProfileOptions(VideoBandwidthProfileOptions videoBandwidthProfileOptions) {
        Preconditions.checkNotNull(videoBandwidthProfileOptions, "VideoBandwidthProfileOptions should not be null");
        this.videoBandwidthProfileOptions = videoBandwidthProfileOptions;
    }

    public VideoBandwidthProfileOptions getVideoBandwidthProfileOptions() {
        return this.videoBandwidthProfileOptions;
    }
}
