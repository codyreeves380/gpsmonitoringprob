package tvi.webrtc;

import javax.annotation.Nullable;

/* JADX INFO: loaded from: classes2.dex */
public class DefaultVideoDecoderFactory implements VideoDecoderFactory {
    private final HardwareVideoDecoderFactory hardwareVideoDecoderFactory;
    private final SoftwareVideoDecoderFactory softwareVideoDecoderFactory = new SoftwareVideoDecoderFactory();

    public DefaultVideoDecoderFactory(EglBase.Context context) {
        this.hardwareVideoDecoderFactory = new HardwareVideoDecoderFactory(context, false);
    }

    @Override // tvi.webrtc.VideoDecoderFactory
    @Nullable
    public VideoDecoder createDecoder(String str) {
        VideoDecoder videoDecoderCreateDecoder = this.hardwareVideoDecoderFactory.createDecoder(str);
        return videoDecoderCreateDecoder != null ? videoDecoderCreateDecoder : this.softwareVideoDecoderFactory.createDecoder(str);
    }
}
