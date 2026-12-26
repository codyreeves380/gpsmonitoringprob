package tvi.webrtc.audio;

/* JADX INFO: loaded from: classes2.dex */
@Deprecated
public class LegacyAudioDeviceModule implements AudioDeviceModule {
    @Override // tvi.webrtc.audio.AudioDeviceModule
    public long getNativeAudioDeviceModulePointer() {
        return 0L;
    }

    @Override // tvi.webrtc.audio.AudioDeviceModule
    public void release() {
    }

    public static AudioDeviceModule Create() {
        return new LegacyAudioDeviceModule();
    }

    @Override // tvi.webrtc.audio.AudioDeviceModule
    public void setSpeakerMute(boolean z) {
        tvi.webrtc.voiceengine.WebRtcAudioTrack.setSpeakerMute(z);
    }

    @Override // tvi.webrtc.audio.AudioDeviceModule
    public void setMicrophoneMute(boolean z) {
        tvi.webrtc.voiceengine.WebRtcAudioRecord.setMicrophoneMute(z);
    }
}
