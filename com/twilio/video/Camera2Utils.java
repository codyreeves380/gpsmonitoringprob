package com.twilio.video;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;

/* JADX INFO: loaded from: classes.dex */
class Camera2Utils {
    private static final Logger logger = Logger.getLogger(Camera2Utils.class);

    Camera2Utils() {
    }

    static boolean cameraIdSupported(Context context, String str) {
        try {
            for (String str2 : ((CameraManager) context.getSystemService("camera")).getCameraIdList()) {
                if (str.equals(str2)) {
                    return true;
                }
            }
        } catch (CameraAccessException e) {
            logger.e(e.getMessage());
        }
        return false;
    }
}
