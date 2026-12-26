package com.twilio.video;

import java.util.List;

/* JADX INFO: loaded from: classes.dex */
class MediaOptions {
    private final String audioFilePath;
    private final List<VideoCodec> fakeVideoCodecs;

    private MediaOptions(Builder builder) {
        this.fakeVideoCodecs = builder.fakeVideoCodecs;
        this.audioFilePath = builder.audioFilePath;
    }

    static class Builder {
        private String audioFilePath;
        private List<VideoCodec> fakeVideoCodecs;

        Builder() {
        }

        Builder fakeVideoCodecs(List<VideoCodec> list) {
            this.fakeVideoCodecs = list;
            return this;
        }

        Builder audioFilePath(String str) {
            Preconditions.checkNotNull("audioFilePath should not be null", str);
            this.audioFilePath = str;
            return this;
        }

        MediaOptions build() {
            return new MediaOptions(this);
        }
    }
}
