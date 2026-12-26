package org.apache.cordova.twiliovideo;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.twilio.video.CameraCapturer;
import com.twilio.video.ConnectOptions;
import com.twilio.video.LocalAudioTrack;
import com.twilio.video.LocalParticipant;
import com.twilio.video.LocalVideoTrack;
import com.twilio.video.NetworkQualityLevel;
import com.twilio.video.RemoteAudioTrack;
import com.twilio.video.RemoteAudioTrackPublication;
import com.twilio.video.RemoteDataTrack;
import com.twilio.video.RemoteDataTrackPublication;
import com.twilio.video.RemoteParticipant;
import com.twilio.video.RemoteVideoTrack;
import com.twilio.video.RemoteVideoTrackPublication;
import com.twilio.video.Room;
import com.twilio.video.TrackPriority;
import com.twilio.video.TwilioException;
import com.twilio.video.Video;
import com.twilio.video.VideoRenderer;
import com.twilio.video.VideoTrack;
import com.twilio.video.VideoView;
import java.util.Collections;
import java.util.List;
import org.json.JSONObject;
import tvi.webrtc.MediaStreamTrack;

/* JADX INFO: loaded from: classes2.dex */
public class TwilioVideoActivity extends AppCompatActivity implements CallActionObserver {
    private static FakeR FAKE_R = null;
    private static final String LOCAL_AUDIO_TRACK_NAME = "microphone";
    private static final String LOCAL_VIDEO_TRACK_NAME = "camera";
    private static final int PERMISSIONS_REQUEST_CODE = 1;
    private String accessToken;
    private AudioManager audioManager;
    private CameraCapturerCompat cameraCapturer;
    private CallConfig config;
    private FloatingActionButton connectActionFab;
    private boolean disconnectedFromOnDestroy;
    private LocalAudioTrack localAudioTrack;
    private LocalParticipant localParticipant;
    private FloatingActionButton localVideoActionFab;
    private LocalVideoTrack localVideoTrack;
    private VideoRenderer localVideoView;
    private FloatingActionButton muteActionFab;
    private String participantIdentity;
    private int previousAudioMode;
    private boolean previousMicrophoneMute;
    private VideoView primaryVideoView;
    private Room room;
    private String roomId;
    private FloatingActionButton switchAudioActionFab;
    private FloatingActionButton switchCameraActionFab;
    private VideoView thumbnailVideoView;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        TwilioVideoManager.getInstance().setActionListenerObserver(this);
        FAKE_R = new FakeR(this);
        publishEvent(CallEvent.OPENED);
        setContentView(FAKE_R.getLayout("activity_video"));
        this.primaryVideoView = (VideoView) findViewById(FAKE_R.getId("primary_video_view"));
        this.thumbnailVideoView = (VideoView) findViewById(FAKE_R.getId("thumbnail_video_view"));
        this.connectActionFab = (FloatingActionButton) findViewById(FAKE_R.getId("connect_action_fab"));
        this.switchCameraActionFab = (FloatingActionButton) findViewById(FAKE_R.getId("switch_camera_action_fab"));
        this.localVideoActionFab = (FloatingActionButton) findViewById(FAKE_R.getId("local_video_action_fab"));
        this.muteActionFab = (FloatingActionButton) findViewById(FAKE_R.getId("mute_action_fab"));
        this.switchAudioActionFab = (FloatingActionButton) findViewById(FAKE_R.getId("switch_audio_action_fab"));
        setVolumeControlStream(0);
        AudioManager audioManager = (AudioManager) getSystemService(MediaStreamTrack.AUDIO_TRACK_KIND);
        this.audioManager = audioManager;
        audioManager.setSpeakerphoneOn(true);
        Intent intent = getIntent();
        this.accessToken = intent.getStringExtra("token");
        this.roomId = intent.getStringExtra("roomId");
        this.config = (CallConfig) intent.getSerializableExtra("config");
        Log.d(TwilioVideo.TAG, "BEFORE REQUEST PERMISSIONS");
        if (!hasPermissionForCameraAndMicrophone()) {
            Log.d(TwilioVideo.TAG, "REQUEST PERMISSIONS");
            requestPermissions();
        } else {
            Log.d(TwilioVideo.TAG, "PERMISSIONS OK. CREATE LOCAL MEDIA");
            createAudioAndVideoTracks();
            connectToRoom();
        }
        initializeUI();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (i == 1) {
            boolean z = true;
            for (int i2 : iArr) {
                z &= i2 == 0;
            }
            if (z) {
                createAudioAndVideoTracks();
                connectToRoom();
            } else {
                publishEvent(CallEvent.PERMISSIONS_REQUIRED);
                handleConnectionError(this.config.getI18nConnectionError());
            }
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.localVideoTrack == null && hasPermissionForCameraAndMicrophone()) {
            LocalVideoTrack localVideoTrackCreate = LocalVideoTrack.create((Context) this, true, this.cameraCapturer.getVideoCapturer(), LOCAL_VIDEO_TRACK_NAME);
            this.localVideoTrack = localVideoTrackCreate;
            localVideoTrackCreate.addRenderer(this.thumbnailVideoView);
            LocalParticipant localParticipant = this.localParticipant;
            if (localParticipant != null) {
                localParticipant.publishTrack(this.localVideoTrack);
            }
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        LocalVideoTrack localVideoTrack = this.localVideoTrack;
        if (localVideoTrack != null) {
            LocalParticipant localParticipant = this.localParticipant;
            if (localParticipant != null) {
                localParticipant.unpublishTrack(localVideoTrack);
            }
            this.localVideoTrack.release();
            this.localVideoTrack = null;
        }
        super.onPause();
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.config.isDisableBackButton()) {
            return;
        }
        super.onBackPressed();
        overridePendingTransition(0, 0);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        Room room = this.room;
        if (room != null && room.getState() != Room.State.DISCONNECTED) {
            this.room.disconnect();
            this.disconnectedFromOnDestroy = true;
        }
        LocalAudioTrack localAudioTrack = this.localAudioTrack;
        if (localAudioTrack != null) {
            localAudioTrack.release();
            this.localAudioTrack = null;
        }
        LocalVideoTrack localVideoTrack = this.localVideoTrack;
        if (localVideoTrack != null) {
            localVideoTrack.release();
            this.localVideoTrack = null;
        }
        publishEvent(CallEvent.CLOSED);
        TwilioVideoManager.getInstance().setActionListenerObserver(null);
        super.onDestroy();
    }

    private boolean hasPermissionForCameraAndMicrophone() {
        return ContextCompat.checkSelfPermission(this, "android.permission.CAMERA") == 0 && ContextCompat.checkSelfPermission(this, "android.permission.RECORD_AUDIO") == 0;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, TwilioVideo.PERMISSIONS_REQUIRED, 1);
    }

    private void createAudioAndVideoTracks() {
        this.localAudioTrack = LocalAudioTrack.create((Context) this, true, LOCAL_AUDIO_TRACK_NAME);
        CameraCapturerCompat cameraCapturerCompat = new CameraCapturerCompat(this, getAvailableCameraSource());
        this.cameraCapturer = cameraCapturerCompat;
        this.localVideoTrack = LocalVideoTrack.create((Context) this, true, cameraCapturerCompat.getVideoCapturer(), LOCAL_VIDEO_TRACK_NAME);
        moveLocalVideoToThumbnailView();
    }

    private CameraCapturer.CameraSource getAvailableCameraSource() {
        if (CameraCapturer.isSourceAvailable(CameraCapturer.CameraSource.FRONT_CAMERA)) {
            return CameraCapturer.CameraSource.FRONT_CAMERA;
        }
        return CameraCapturer.CameraSource.BACK_CAMERA;
    }

    private void connectToRoom() {
        configureAudio(true);
        ConnectOptions.Builder builderEnableIceGatheringOnAnyAddressPorts = new ConnectOptions.Builder(this.accessToken).roomName(this.roomId).enableIceGatheringOnAnyAddressPorts(true);
        LocalAudioTrack localAudioTrack = this.localAudioTrack;
        if (localAudioTrack != null) {
            builderEnableIceGatheringOnAnyAddressPorts.audioTracks(Collections.singletonList(localAudioTrack));
        }
        LocalVideoTrack localVideoTrack = this.localVideoTrack;
        if (localVideoTrack != null) {
            builderEnableIceGatheringOnAnyAddressPorts.videoTracks(Collections.singletonList(localVideoTrack));
        }
        this.room = Video.connect(this, builderEnableIceGatheringOnAnyAddressPorts.build(), roomListener());
    }

    private void initializeUI() {
        setDisconnectAction();
        if (this.config.getPrimaryColorHex() != null) {
            this.connectActionFab.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(this.config.getPrimaryColorHex())));
        }
        if (this.config.getSecondaryColorHex() != null) {
            ColorStateList colorStateListValueOf = ColorStateList.valueOf(Color.parseColor(this.config.getSecondaryColorHex()));
            this.switchCameraActionFab.setBackgroundTintList(colorStateListValueOf);
            this.localVideoActionFab.setBackgroundTintList(colorStateListValueOf);
            this.muteActionFab.setBackgroundTintList(colorStateListValueOf);
            this.switchAudioActionFab.setBackgroundTintList(colorStateListValueOf);
        }
        this.switchCameraActionFab.show();
        this.switchCameraActionFab.setOnClickListener(switchCameraClickListener());
        this.localVideoActionFab.show();
        this.localVideoActionFab.setOnClickListener(localVideoClickListener());
        this.muteActionFab.show();
        this.muteActionFab.setOnClickListener(muteClickListener());
        this.switchAudioActionFab.show();
        this.switchAudioActionFab.setOnClickListener(switchAudioClickListener());
    }

    private void setDisconnectAction() {
        this.connectActionFab.setImageDrawable(ContextCompat.getDrawable(this, FAKE_R.getDrawable("ic_call_end_white_24px")));
        this.connectActionFab.show();
        this.connectActionFab.setOnClickListener(disconnectClickListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addRemoteParticipant(RemoteParticipant remoteParticipant) {
        this.participantIdentity = remoteParticipant.getIdentity();
        if (remoteParticipant.getRemoteVideoTracks().size() > 0) {
            RemoteVideoTrackPublication remoteVideoTrackPublication = remoteParticipant.getRemoteVideoTracks().get(0);
            if (remoteVideoTrackPublication.isTrackSubscribed()) {
                addRemoteParticipantVideo(remoteVideoTrackPublication.getRemoteVideoTrack());
            }
        }
        remoteParticipant.setListener(remoteParticipantListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addRemoteParticipantVideo(VideoTrack videoTrack) {
        this.primaryVideoView.setVisibility(0);
        this.primaryVideoView.setMirror(false);
        videoTrack.addRenderer(this.primaryVideoView);
    }

    private void moveLocalVideoToThumbnailView() {
        VideoView videoView;
        if (this.thumbnailVideoView.getVisibility() == 8) {
            this.thumbnailVideoView.setVisibility(0);
            LocalVideoTrack localVideoTrack = this.localVideoTrack;
            if (localVideoTrack != null) {
                localVideoTrack.removeRenderer(this.primaryVideoView);
                this.localVideoTrack.addRenderer(this.thumbnailVideoView);
            }
            if (this.localVideoView != null && (videoView = this.thumbnailVideoView) != null) {
                this.localVideoView = videoView;
            }
            this.thumbnailVideoView.setMirror(this.cameraCapturer.getCameraSource() == CameraCapturer.CameraSource.FRONT_CAMERA);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeRemoteParticipant(RemoteParticipant remoteParticipant) {
        if (remoteParticipant.getIdentity().equals(this.participantIdentity) && remoteParticipant.getRemoteVideoTracks().size() > 0) {
            RemoteVideoTrackPublication remoteVideoTrackPublication = remoteParticipant.getRemoteVideoTracks().get(0);
            if (remoteVideoTrackPublication.isTrackSubscribed()) {
                removeParticipantVideo(remoteVideoTrackPublication.getRemoteVideoTrack());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeParticipantVideo(VideoTrack videoTrack) {
        this.primaryVideoView.setVisibility(8);
        videoTrack.removeRenderer(this.primaryVideoView);
    }

    private Room.Listener roomListener() {
        return new Room.Listener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.1
            @Override // com.twilio.video.Room.Listener
            public /* synthetic */ void onDominantSpeakerChanged(Room room, RemoteParticipant remoteParticipant) {
                Room.logger.d("onDominantSpeakerChanged");
            }

            @Override // com.twilio.video.Room.Listener
            public void onConnected(Room room) {
                TwilioVideoActivity.this.localParticipant = room.getLocalParticipant();
                TwilioVideoActivity.this.publishEvent(CallEvent.CONNECTED);
                List<RemoteParticipant> remoteParticipants = room.getRemoteParticipants();
                if (remoteParticipants == null || remoteParticipants.isEmpty()) {
                    return;
                }
                TwilioVideoActivity.this.addRemoteParticipant(remoteParticipants.get(0));
            }

            @Override // com.twilio.video.Room.Listener
            public void onConnectFailure(Room room, TwilioException twilioException) {
                TwilioVideoActivity.this.publishEvent(CallEvent.CONNECT_FAILURE, TwilioVideoUtils.convertToJSON(twilioException));
                TwilioVideoActivity twilioVideoActivity = TwilioVideoActivity.this;
                twilioVideoActivity.handleConnectionError(twilioVideoActivity.config.getI18nConnectionError());
            }

            @Override // com.twilio.video.Room.Listener
            public void onReconnecting(Room room, TwilioException twilioException) {
                TwilioVideoActivity.this.publishEvent(CallEvent.RECONNECTING, TwilioVideoUtils.convertToJSON(twilioException));
            }

            @Override // com.twilio.video.Room.Listener
            public void onReconnected(Room room) {
                TwilioVideoActivity.this.publishEvent(CallEvent.RECONNECTED);
            }

            @Override // com.twilio.video.Room.Listener
            public void onDisconnected(Room room, TwilioException twilioException) {
                TwilioVideoActivity.this.localParticipant = null;
                TwilioVideoActivity.this.room = null;
                if (!TwilioVideoActivity.this.disconnectedFromOnDestroy && twilioException != null) {
                    TwilioVideoActivity.this.publishEvent(CallEvent.DISCONNECTED_WITH_ERROR, TwilioVideoUtils.convertToJSON(twilioException));
                    TwilioVideoActivity twilioVideoActivity = TwilioVideoActivity.this;
                    twilioVideoActivity.handleConnectionError(twilioVideoActivity.config.getI18nDisconnectedWithError());
                    return;
                }
                TwilioVideoActivity.this.publishEvent(CallEvent.DISCONNECTED);
            }

            @Override // com.twilio.video.Room.Listener
            public void onParticipantConnected(Room room, RemoteParticipant remoteParticipant) {
                TwilioVideoActivity.this.publishEvent(CallEvent.PARTICIPANT_CONNECTED);
                TwilioVideoActivity.this.addRemoteParticipant(remoteParticipant);
            }

            @Override // com.twilio.video.Room.Listener
            public void onParticipantDisconnected(Room room, RemoteParticipant remoteParticipant) {
                TwilioVideoActivity.this.publishEvent(CallEvent.PARTICIPANT_DISCONNECTED);
                TwilioVideoActivity.this.removeRemoteParticipant(remoteParticipant);
            }

            @Override // com.twilio.video.Room.Listener
            public void onRecordingStarted(Room room) {
                Log.d(TwilioVideo.TAG, "onRecordingStarted");
            }

            @Override // com.twilio.video.Room.Listener
            public void onRecordingStopped(Room room) {
                Log.d(TwilioVideo.TAG, "onRecordingStopped");
            }
        };
    }

    private RemoteParticipant.Listener remoteParticipantListener() {
        return new RemoteParticipant.Listener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.2
            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onAudioTrackDisabled(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication) {
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onAudioTrackEnabled(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication) {
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public /* synthetic */ void onAudioTrackPublishPriorityChanged(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, TrackPriority trackPriority) {
                RemoteParticipant.Listener.CC.$default$onAudioTrackPublishPriorityChanged(this, remoteParticipant, remoteAudioTrackPublication, trackPriority);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public /* synthetic */ void onDataTrackPublishPriorityChanged(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, TrackPriority trackPriority) {
                RemoteParticipant.Listener.CC.$default$onDataTrackPublishPriorityChanged(this, remoteParticipant, remoteDataTrackPublication, trackPriority);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public /* synthetic */ void onNetworkQualityLevelChanged(RemoteParticipant remoteParticipant, NetworkQualityLevel networkQualityLevel) {
                RemoteParticipant.Listener.CC.$default$onNetworkQualityLevelChanged(this, remoteParticipant, networkQualityLevel);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onVideoTrackDisabled(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication) {
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onVideoTrackEnabled(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication) {
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public /* synthetic */ void onVideoTrackPublishPriorityChanged(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, TrackPriority trackPriority) {
                RemoteParticipant.Listener.CC.$default$onVideoTrackPublishPriorityChanged(this, remoteParticipant, remoteVideoTrackPublication, trackPriority);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public /* synthetic */ void onVideoTrackSwitchedOff(RemoteParticipant remoteParticipant, RemoteVideoTrack remoteVideoTrack) {
                RemoteParticipant.Listener.CC.$default$onVideoTrackSwitchedOff(this, remoteParticipant, remoteVideoTrack);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public /* synthetic */ void onVideoTrackSwitchedOn(RemoteParticipant remoteParticipant, RemoteVideoTrack remoteVideoTrack) {
                RemoteParticipant.Listener.CC.$default$onVideoTrackSwitchedOn(this, remoteParticipant, remoteVideoTrack);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onAudioTrackPublished(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication) {
                Log.i(TwilioVideo.TAG, String.format("onAudioTrackPublished: [RemoteParticipant: identity=%s], [RemoteAudioTrackPublication: sid=%s, enabled=%b, subscribed=%b, name=%s]", remoteParticipant.getIdentity(), remoteAudioTrackPublication.getTrackSid(), Boolean.valueOf(remoteAudioTrackPublication.isTrackEnabled()), Boolean.valueOf(remoteAudioTrackPublication.isTrackSubscribed()), remoteAudioTrackPublication.getTrackName()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onAudioTrackUnpublished(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication) {
                Log.i(TwilioVideo.TAG, String.format("onAudioTrackUnpublished: [RemoteParticipant: identity=%s], [RemoteAudioTrackPublication: sid=%s, enabled=%b, subscribed=%b, name=%s]", remoteParticipant.getIdentity(), remoteAudioTrackPublication.getTrackSid(), Boolean.valueOf(remoteAudioTrackPublication.isTrackEnabled()), Boolean.valueOf(remoteAudioTrackPublication.isTrackSubscribed()), remoteAudioTrackPublication.getTrackName()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onAudioTrackSubscribed(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteAudioTrack remoteAudioTrack) {
                Log.i(TwilioVideo.TAG, String.format("onAudioTrackSubscribed: [RemoteParticipant: identity=%s], [RemoteAudioTrack: enabled=%b, playbackEnabled=%b, name=%s]", remoteParticipant.getIdentity(), Boolean.valueOf(remoteAudioTrack.isEnabled()), Boolean.valueOf(remoteAudioTrack.isPlaybackEnabled()), remoteAudioTrack.getName()));
                TwilioVideoActivity.this.publishEvent(CallEvent.AUDIO_TRACK_ADDED);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onAudioTrackSubscriptionFailed(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, TwilioException twilioException) {
                Log.i(TwilioVideo.TAG, String.format("onAudioTrackSubscriptionFailed: [RemoteParticipant: identity=%s], [RemoteAudioTrackPublication: sid=%b, name=%s][TwilioException: code=%d, message=%s]", remoteParticipant.getIdentity(), remoteAudioTrackPublication.getTrackSid(), remoteAudioTrackPublication.getTrackName(), Integer.valueOf(twilioException.getCode()), twilioException.getMessage()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onAudioTrackUnsubscribed(RemoteParticipant remoteParticipant, RemoteAudioTrackPublication remoteAudioTrackPublication, RemoteAudioTrack remoteAudioTrack) {
                Log.i(TwilioVideo.TAG, String.format("onAudioTrackUnsubscribed: [RemoteParticipant: identity=%s], [RemoteAudioTrack: enabled=%b, playbackEnabled=%b, name=%s]", remoteParticipant.getIdentity(), Boolean.valueOf(remoteAudioTrack.isEnabled()), Boolean.valueOf(remoteAudioTrack.isPlaybackEnabled()), remoteAudioTrack.getName()));
                TwilioVideoActivity.this.publishEvent(CallEvent.AUDIO_TRACK_REMOVED);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onVideoTrackPublished(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication) {
                Log.i(TwilioVideo.TAG, String.format("onVideoTrackPublished: [RemoteParticipant: identity=%s], [RemoteVideoTrackPublication: sid=%s, enabled=%b, subscribed=%b, name=%s]", remoteParticipant.getIdentity(), remoteVideoTrackPublication.getTrackSid(), Boolean.valueOf(remoteVideoTrackPublication.isTrackEnabled()), Boolean.valueOf(remoteVideoTrackPublication.isTrackSubscribed()), remoteVideoTrackPublication.getTrackName()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onVideoTrackUnpublished(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication) {
                Log.i(TwilioVideo.TAG, String.format("onVideoTrackUnpublished: [RemoteParticipant: identity=%s], [RemoteVideoTrackPublication: sid=%s, enabled=%b, subscribed=%b, name=%s]", remoteParticipant.getIdentity(), remoteVideoTrackPublication.getTrackSid(), Boolean.valueOf(remoteVideoTrackPublication.isTrackEnabled()), Boolean.valueOf(remoteVideoTrackPublication.isTrackSubscribed()), remoteVideoTrackPublication.getTrackName()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onVideoTrackSubscribed(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteVideoTrack remoteVideoTrack) {
                Log.i(TwilioVideo.TAG, String.format("onVideoTrackSubscribed: [RemoteParticipant: identity=%s], [RemoteVideoTrack: enabled=%b, name=%s]", remoteParticipant.getIdentity(), Boolean.valueOf(remoteVideoTrack.isEnabled()), remoteVideoTrack.getName()));
                TwilioVideoActivity.this.publishEvent(CallEvent.VIDEO_TRACK_ADDED);
                TwilioVideoActivity.this.addRemoteParticipantVideo(remoteVideoTrack);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onVideoTrackSubscriptionFailed(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, TwilioException twilioException) {
                Log.i(TwilioVideo.TAG, String.format("onVideoTrackSubscriptionFailed: [RemoteParticipant: identity=%s], [RemoteVideoTrackPublication: sid=%b, name=%s][TwilioException: code=%d, message=%s]", remoteParticipant.getIdentity(), remoteVideoTrackPublication.getTrackSid(), remoteVideoTrackPublication.getTrackName(), Integer.valueOf(twilioException.getCode()), twilioException.getMessage()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onVideoTrackUnsubscribed(RemoteParticipant remoteParticipant, RemoteVideoTrackPublication remoteVideoTrackPublication, RemoteVideoTrack remoteVideoTrack) {
                Log.i(TwilioVideo.TAG, String.format("onVideoTrackUnsubscribed: [RemoteParticipant: identity=%s], [RemoteVideoTrack: enabled=%b, name=%s]", remoteParticipant.getIdentity(), Boolean.valueOf(remoteVideoTrack.isEnabled()), remoteVideoTrack.getName()));
                TwilioVideoActivity.this.publishEvent(CallEvent.VIDEO_TRACK_REMOVED);
                TwilioVideoActivity.this.removeParticipantVideo(remoteVideoTrack);
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onDataTrackPublished(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication) {
                Log.i(TwilioVideo.TAG, String.format("onDataTrackPublished: [RemoteParticipant: identity=%s], [RemoteDataTrackPublication: sid=%s, enabled=%b, subscribed=%b, name=%s]", remoteParticipant.getIdentity(), remoteDataTrackPublication.getTrackSid(), Boolean.valueOf(remoteDataTrackPublication.isTrackEnabled()), Boolean.valueOf(remoteDataTrackPublication.isTrackSubscribed()), remoteDataTrackPublication.getTrackName()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onDataTrackUnpublished(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication) {
                Log.i(TwilioVideo.TAG, String.format("onDataTrackUnpublished: [RemoteParticipant: identity=%s], [RemoteDataTrackPublication: sid=%s, enabled=%b, subscribed=%b, name=%s]", remoteParticipant.getIdentity(), remoteDataTrackPublication.getTrackSid(), Boolean.valueOf(remoteDataTrackPublication.isTrackEnabled()), Boolean.valueOf(remoteDataTrackPublication.isTrackSubscribed()), remoteDataTrackPublication.getTrackName()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onDataTrackSubscribed(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, RemoteDataTrack remoteDataTrack) {
                Log.i(TwilioVideo.TAG, String.format("onDataTrackSubscribed: [RemoteParticipant: identity=%s], [RemoteDataTrack: enabled=%b, name=%s]", remoteParticipant.getIdentity(), Boolean.valueOf(remoteDataTrack.isEnabled()), remoteDataTrack.getName()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onDataTrackSubscriptionFailed(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, TwilioException twilioException) {
                Log.i(TwilioVideo.TAG, String.format("onDataTrackSubscriptionFailed: [RemoteParticipant: identity=%s], [RemoteDataTrackPublication: sid=%b, name=%s][TwilioException: code=%d, message=%s]", remoteParticipant.getIdentity(), remoteDataTrackPublication.getTrackSid(), remoteDataTrackPublication.getTrackName(), Integer.valueOf(twilioException.getCode()), twilioException.getMessage()));
            }

            @Override // com.twilio.video.RemoteParticipant.Listener
            public void onDataTrackUnsubscribed(RemoteParticipant remoteParticipant, RemoteDataTrackPublication remoteDataTrackPublication, RemoteDataTrack remoteDataTrack) {
                Log.i(TwilioVideo.TAG, String.format("onDataTrackUnsubscribed: [RemoteParticipant: identity=%s], [RemoteDataTrack: enabled=%b, name=%s]", remoteParticipant.getIdentity(), Boolean.valueOf(remoteDataTrack.isEnabled()), remoteDataTrack.getName()));
            }
        };
    }

    private View.OnClickListener disconnectClickListener() {
        return new View.OnClickListener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (TwilioVideoActivity.this.config.isHangUpInApp()) {
                    TwilioVideoActivity.this.publishEvent(CallEvent.HANG_UP);
                } else {
                    TwilioVideoActivity.this.onDisconnect();
                }
            }
        };
    }

    private View.OnClickListener switchCameraClickListener() {
        return new View.OnClickListener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (TwilioVideoActivity.this.cameraCapturer != null) {
                    CameraCapturer.CameraSource cameraSource = TwilioVideoActivity.this.cameraCapturer.getCameraSource();
                    TwilioVideoActivity.this.cameraCapturer.switchCamera();
                    if (TwilioVideoActivity.this.thumbnailVideoView.getVisibility() == 0) {
                        TwilioVideoActivity.this.thumbnailVideoView.setMirror(cameraSource == CameraCapturer.CameraSource.BACK_CAMERA);
                    } else {
                        TwilioVideoActivity.this.primaryVideoView.setMirror(cameraSource == CameraCapturer.CameraSource.BACK_CAMERA);
                    }
                }
            }
        };
    }

    private View.OnClickListener switchAudioClickListener() {
        return new View.OnClickListener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                FakeR fakeR;
                String str;
                if (TwilioVideoActivity.this.audioManager.isSpeakerphoneOn()) {
                    TwilioVideoActivity.this.audioManager.setSpeakerphoneOn(false);
                } else {
                    TwilioVideoActivity.this.audioManager.setSpeakerphoneOn(true);
                }
                if (TwilioVideoActivity.this.audioManager.isSpeakerphoneOn()) {
                    fakeR = TwilioVideoActivity.FAKE_R;
                    str = "ic_phonelink_ring_white_24dp";
                } else {
                    fakeR = TwilioVideoActivity.FAKE_R;
                    str = "ic_volume_headhphones_white_24dp";
                }
                TwilioVideoActivity.this.switchAudioActionFab.setImageDrawable(ContextCompat.getDrawable(TwilioVideoActivity.this, fakeR.getDrawable(str)));
            }
        };
    }

    private View.OnClickListener localVideoClickListener() {
        return new View.OnClickListener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int drawable;
                if (TwilioVideoActivity.this.localVideoTrack != null) {
                    boolean z = !TwilioVideoActivity.this.localVideoTrack.isEnabled();
                    TwilioVideoActivity.this.localVideoTrack.enable(z);
                    if (z) {
                        drawable = TwilioVideoActivity.FAKE_R.getDrawable("ic_videocam_green_24px");
                        TwilioVideoActivity.this.switchCameraActionFab.show();
                    } else {
                        drawable = TwilioVideoActivity.FAKE_R.getDrawable("ic_videocam_off_red_24px");
                        TwilioVideoActivity.this.switchCameraActionFab.hide();
                    }
                    TwilioVideoActivity.this.localVideoActionFab.setImageDrawable(ContextCompat.getDrawable(TwilioVideoActivity.this, drawable));
                }
            }
        };
    }

    private View.OnClickListener muteClickListener() {
        return new View.OnClickListener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                FakeR fakeR;
                String str;
                if (TwilioVideoActivity.this.localAudioTrack != null) {
                    boolean z = !TwilioVideoActivity.this.localAudioTrack.isEnabled();
                    TwilioVideoActivity.this.localAudioTrack.enable(z);
                    if (z) {
                        fakeR = TwilioVideoActivity.FAKE_R;
                        str = "ic_mic_green_24px";
                    } else {
                        fakeR = TwilioVideoActivity.FAKE_R;
                        str = "ic_mic_off_red_24px";
                    }
                    TwilioVideoActivity.this.muteActionFab.setImageDrawable(ContextCompat.getDrawable(TwilioVideoActivity.this, fakeR.getDrawable(str)));
                }
            }
        };
    }

    private void configureAudio(boolean z) {
        if (z) {
            this.previousAudioMode = this.audioManager.getMode();
            requestAudioFocus();
            this.audioManager.setMode(3);
            this.previousMicrophoneMute = this.audioManager.isMicrophoneMute();
            this.audioManager.setMicrophoneMute(false);
            return;
        }
        this.audioManager.setMode(this.previousAudioMode);
        this.audioManager.abandonAudioFocus(null);
        this.audioManager.setMicrophoneMute(this.previousMicrophoneMute);
    }

    private void requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= 26) {
            this.audioManager.requestAudioFocus(new AudioFocusRequest.Builder(2).setAudioAttributes(new AudioAttributes.Builder().setUsage(2).setContentType(1).build()).setAcceptsDelayedFocusGain(true).setOnAudioFocusChangeListener(new AudioManager.OnAudioFocusChangeListener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.8
                @Override // android.media.AudioManager.OnAudioFocusChangeListener
                public void onAudioFocusChange(int i) {
                }
            }).build());
            return;
        }
        this.audioManager.requestAudioFocus(null, 0, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConnectionError(String str) {
        if (this.config.isHandleErrorInApp()) {
            Log.i(TwilioVideo.TAG, "Error handling disabled for the plugin. This error should be handled in the hybrid app");
            finish();
        } else {
            Log.i(TwilioVideo.TAG, "Connection error handled by the plugin");
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(str).setCancelable(false).setPositiveButton(this.config.getI18nAccept(), new DialogInterface.OnClickListener() { // from class: org.apache.cordova.twiliovideo.TwilioVideoActivity.9
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    TwilioVideoActivity.this.finish();
                }
            });
            builder.create().show();
        }
    }

    @Override // org.apache.cordova.twiliovideo.CallActionObserver
    public void onDisconnect() {
        Room room = this.room;
        if (room != null) {
            room.disconnect();
        }
        finish();
    }

    @Override // android.app.Activity
    public void finish() {
        configureAudio(false);
        super.finish();
        overridePendingTransition(0, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void publishEvent(CallEvent callEvent) {
        TwilioVideoManager.getInstance().publishEvent(callEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void publishEvent(CallEvent callEvent, JSONObject jSONObject) {
        TwilioVideoManager.getInstance().publishEvent(callEvent, jSONObject);
    }
}
