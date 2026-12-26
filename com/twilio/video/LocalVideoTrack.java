package com.twilio.video;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class LocalVideoTrack extends VideoTrack {
    private static final double ASPECT_RATIO_TOLERANCE = 0.05d;
    private static final String CAPTURER_MUST_HAVE_ONE_SUPPORTED_FORMAT = "A VideoCapturer must provide at least one supported VideoFormat";
    private final MediaFactory mediaFactory;
    private long nativeLocalVideoTrackHandle;
    private final String nativeTrackHash;
    private final VideoCapturer videoCapturer;
    private final VideoConstraints videoConstraints;
    private static final Logger logger = Logger.getLogger(LocalVideoTrack.class);
    static final VideoConstraints DEFAULT_VIDEO_CONSTRAINTS = new VideoConstraints.Builder().maxFps(30).maxVideoDimensions(VideoDimensions.VGA_VIDEO_DIMENSIONS).build();

    private native long nativeAddRendererWithWants(long j, boolean z);

    private native void nativeEnable(long j, boolean z);

    private native boolean nativeIsEnabled(long j);

    private native void nativeRelease(long j);

    private native void nativeRemoveRendererWithWants(long j, long j2);

    public static LocalVideoTrack create(Context context, boolean z, VideoCapturer videoCapturer) {
        return create(context, z, videoCapturer, null, null);
    }

    public static LocalVideoTrack create(Context context, boolean z, VideoCapturer videoCapturer, VideoConstraints videoConstraints) {
        return create(context, z, videoCapturer, videoConstraints, null);
    }

    public static LocalVideoTrack create(Context context, boolean z, VideoCapturer videoCapturer, String str) {
        return create(context, z, videoCapturer, null, str);
    }

    public static LocalVideoTrack create(Context context, boolean z, VideoCapturer videoCapturer, VideoConstraints videoConstraints, String str) {
        Preconditions.checkNotNull(context, "Context must not be null");
        Preconditions.checkNotNull(videoCapturer, "VideoCapturer must not be null");
        Preconditions.checkState((videoCapturer.getSupportedFormats() == null || videoCapturer.getSupportedFormats().isEmpty()) ? false : true, CAPTURER_MUST_HAVE_ONE_SUPPORTED_FORMAT);
        Object obj = new Object();
        MediaFactory mediaFactoryInstance = MediaFactory.instance(obj, context);
        LocalVideoTrack localVideoTrackCreateVideoTrack = mediaFactoryInstance.createVideoTrack(context, z, videoCapturer, resolveConstraints(videoCapturer, videoConstraints), str);
        if (localVideoTrackCreateVideoTrack == null) {
            logger.e("Failed to create local video track");
        }
        mediaFactoryInstance.release(obj);
        return localVideoTrackCreateVideoTrack;
    }

    public VideoCapturer getVideoCapturer() {
        return this.videoCapturer;
    }

    public VideoConstraints getVideoConstraints() {
        return this.videoConstraints;
    }

    @Override // com.twilio.video.VideoTrack
    public synchronized void addRenderer(VideoRenderer videoRenderer) {
        Preconditions.checkState(!isReleased(), "Cannot add renderer to video track that has been released");
        super.addRenderer(videoRenderer);
    }

    @Override // com.twilio.video.VideoTrack
    public synchronized void removeRenderer(VideoRenderer videoRenderer) {
        Preconditions.checkState(!isReleased(), "Cannot remove renderer from video track that has been released");
        super.removeRenderer(videoRenderer);
    }

    @Override // com.twilio.video.VideoTrack, com.twilio.video.Track
    public synchronized boolean isEnabled() {
        if (!isReleased()) {
            return nativeIsEnabled(this.nativeLocalVideoTrackHandle);
        }
        logger.e("Local video track is not enabled because it has been released");
        return false;
    }

    @Override // com.twilio.video.VideoTrack, com.twilio.video.Track
    public String getName() {
        return super.getName();
    }

    public synchronized void enable(boolean z) {
        if (!isReleased()) {
            nativeEnable(this.nativeLocalVideoTrackHandle, z);
        } else {
            logger.e("Cannot enable a local video track that has been removed");
        }
    }

    @Override // com.twilio.video.VideoTrack
    public synchronized void release() {
        if (!isReleased()) {
            super.release();
            nativeRelease(this.nativeLocalVideoTrackHandle);
            this.nativeLocalVideoTrackHandle = 0L;
            this.mediaFactory.release(this);
        }
    }

    LocalVideoTrack(long j, boolean z, VideoCapturer videoCapturer, VideoConstraints videoConstraints, tvi.webrtc.VideoTrack videoTrack, String str, String str2, Context context) {
        super(videoTrack, z, str2);
        this.nativeTrackHash = str;
        this.nativeLocalVideoTrackHandle = j;
        this.videoCapturer = videoCapturer;
        this.videoConstraints = videoConstraints;
        this.mediaFactory = MediaFactory.instance(this, context);
    }

    long addRendererWithWants(VideoRenderer videoRenderer, boolean z) {
        long jNativeAddRendererWithWants = nativeAddRendererWithWants(this.nativeLocalVideoTrackHandle, z);
        super.addRenderer(videoRenderer);
        return jNativeAddRendererWithWants;
    }

    void removeRendererWithWants(long j) {
        nativeRemoveRendererWithWants(this.nativeLocalVideoTrackHandle, j);
    }

    private static VideoConstraints resolveConstraints(VideoCapturer videoCapturer, VideoConstraints videoConstraints) {
        if (videoConstraints != null && constraintsCompatible(videoCapturer, videoConstraints)) {
            return videoConstraints;
        }
        logger.e("Applying VideoConstraints closest to 640x480@30 FPS.");
        return getClosestCompatibleVideoConstraints(videoCapturer, DEFAULT_VIDEO_CONSTRAINTS);
    }

    static boolean constraintsCompatible(VideoCapturer videoCapturer, VideoConstraints videoConstraints) {
        boolean z;
        Iterator<VideoFormat> it = videoCapturer.getSupportedFormats().iterator();
        do {
            if (it.hasNext()) {
                VideoFormat next = it.next();
                VideoDimensions minVideoDimensions = videoConstraints.getMinVideoDimensions();
                VideoDimensions maxVideoDimensions = videoConstraints.getMaxVideoDimensions();
                AspectRatio aspectRatio = videoConstraints.getAspectRatio();
                int minFps = videoConstraints.getMinFps();
                int maxFps = videoConstraints.getMaxFps();
                z = minVideoDimensions.width <= next.dimensions.width && minVideoDimensions.height <= next.dimensions.height && minFps <= next.framerate;
                if (maxVideoDimensions.width > 0) {
                    z &= maxVideoDimensions.width >= next.dimensions.width;
                }
                if (maxVideoDimensions.height > 0) {
                    z &= maxVideoDimensions.height >= next.dimensions.height;
                }
                if (maxFps > 0) {
                    z &= maxFps <= next.framerate;
                }
                if (aspectRatio.numerator > 0 && aspectRatio.denominator > 0) {
                    z &= Math.abs((((double) next.dimensions.width) / ((double) next.dimensions.height)) - (((double) aspectRatio.numerator) / ((double) aspectRatio.denominator))) < ASPECT_RATIO_TOLERANCE;
                }
            } else {
                logger.e("VideoConstraints are not compatible with VideoCapturer");
                return false;
            }
        } while (!z);
        logger.i("VideoConstraints are compatible with VideoCapturer");
        return true;
    }

    private static VideoConstraints getClosestCompatibleVideoConstraints(VideoCapturer videoCapturer, final VideoConstraints videoConstraints) {
        List<VideoFormat> supportedFormats = videoCapturer.getSupportedFormats();
        VideoDimensions videoDimensions = ((VideoFormat) Collections.min(supportedFormats, new ClosestComparator<VideoFormat>() { // from class: com.twilio.video.LocalVideoTrack.1
            {
                super();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            @Override // com.twilio.video.LocalVideoTrack.ClosestComparator
            public int diff(VideoFormat videoFormat) {
                return Math.abs(videoConstraints.getMaxVideoDimensions().width - videoFormat.dimensions.width) + Math.abs(videoConstraints.getMaxVideoDimensions().height - videoFormat.dimensions.height);
            }
        })).dimensions;
        ArrayList arrayList = new ArrayList();
        for (VideoFormat videoFormat : supportedFormats) {
            if (videoFormat.dimensions.equals(videoDimensions)) {
                arrayList.add(Integer.valueOf(videoFormat.framerate));
            }
        }
        return new VideoConstraints.Builder().maxFps(((Integer) Collections.min(arrayList, new ClosestComparator<Integer>() { // from class: com.twilio.video.LocalVideoTrack.2
            {
                super();
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            @Override // com.twilio.video.LocalVideoTrack.ClosestComparator
            public int diff(Integer num) {
                return Math.abs(videoConstraints.getMaxFps() - num.intValue());
            }
        })).intValue()).maxVideoDimensions(videoDimensions).build();
    }

    @Override // com.twilio.video.VideoTrack
    boolean isReleased() {
        return this.nativeLocalVideoTrackHandle == 0;
    }

    String getNativeTrackHash() {
        return this.nativeTrackHash;
    }

    synchronized long getNativeHandle() {
        return this.nativeLocalVideoTrackHandle;
    }

    private static abstract class ClosestComparator<T> implements Comparator<T> {
        abstract int diff(T t);

        private ClosestComparator() {
        }

        @Override // java.util.Comparator
        public int compare(T t, T t2) {
            return diff(t) - diff(t2);
        }
    }
}
