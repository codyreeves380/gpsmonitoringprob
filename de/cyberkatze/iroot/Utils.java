package de.cyberkatze.iroot;

import android.os.Build;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.apache.cordova.LOG;
import org.apache.cordova.PluginResult;

/* JADX INFO: loaded from: classes.dex */
public class Utils {
    private Utils() throws InstantiationException {
        throw new InstantiationException("This class is not for instantiation");
    }

    public static boolean isSelinuxFlagInEnabled() {
        try {
            Class<?> cls = Class.forName("android.os.SystemProperties");
            return "1".equals((String) cls.getMethod("get", String.class).invoke(cls, "ro.build.selinux"));
        } catch (Exception unused) {
            return false;
        }
    }

    public static PluginResult getPluginResultError(String str, Throwable th) {
        String str2 = String.format("[%s] Error: %s", str, th.getMessage());
        LOG.e(Constants.LOG_TAG, str2, th);
        return new PluginResult(PluginResult.Status.ERROR, str2);
    }

    public static boolean canExecuteCommand(String str) {
        Process processExec = null;
        try {
            processExec = Runtime.getRuntime().exec(str);
            return new BufferedReader(new InputStreamReader(processExec.getInputStream())).readLine() != null;
        } catch (Exception e) {
            LOG.e(Constants.LOG_TAG, String.format("[canExecuteCommand] Error: %s", e.getMessage()));
            return false;
        } finally {
            if (processExec != null) {
                processExec.destroy();
            }
        }
    }

    public static void getDeviceInfo() {
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.DEVICE", Build.DEVICE));
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.MODEL", Build.MODEL));
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.MANUFACTURER", Build.MANUFACTURER));
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.BRAND", Build.BRAND));
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.HARDWARE", Build.HARDWARE));
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.PRODUCT", Build.PRODUCT));
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.FINGERPRINT", Build.FINGERPRINT));
        LOG.d(Constants.LOG_TAG, String.format("[getDeviceInfo][%20s][%s]", "Build.HOST", Build.HOST));
    }
}
