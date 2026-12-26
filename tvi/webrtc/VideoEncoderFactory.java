package tvi.webrtc;

import javax.annotation.Nullable;

/* JADX INFO: loaded from: classes2.dex */
public interface VideoEncoderFactory {
    @Nullable
    VideoEncoder createEncoder(VideoCodecInfo videoCodecInfo);

    VideoCodecInfo[] getSupportedCodecs();
}
