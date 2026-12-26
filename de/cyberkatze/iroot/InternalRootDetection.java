package de.cyberkatze.iroot;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import java.io.File;
import java.util.Iterator;
import me.pushy.sdk.lib.paho.internal.wire.MqttWireMessage;
import org.apache.cordova.LOG;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class InternalRootDetection {
    public boolean isRooted(Context context) {
        boolean zIsExistBuildTags = isExistBuildTags();
        boolean zDoesSuperuserApkExist = doesSuperuserApkExist();
        boolean zIsExistSUPath = isExistSUPath();
        boolean zCheckDirPermissions = checkDirPermissions();
        boolean zCheckExecutingCommands = checkExecutingCommands();
        boolean zCheckInstalledPackages = checkInstalledPackages(context);
        boolean zCheckforOverTheAirCertificates = checkforOverTheAirCertificates();
        LOG.d(Constants.LOG_TAG, "check c1 = isExistBuildTags: " + zIsExistBuildTags);
        LOG.d(Constants.LOG_TAG, "check c2 = doesSuperuserApkExist: " + zDoesSuperuserApkExist);
        LOG.d(Constants.LOG_TAG, "check c3 = isExistSUPath: " + zIsExistSUPath);
        LOG.d(Constants.LOG_TAG, "check c4 = checkDirPermissions: " + zCheckDirPermissions);
        LOG.d(Constants.LOG_TAG, "check c5 = checkExecutingCommands: " + zCheckExecutingCommands);
        LOG.d(Constants.LOG_TAG, "check c6 = checkInstalledPackages: " + zCheckInstalledPackages);
        LOG.d(Constants.LOG_TAG, "check c7 = checkforOverTheAirCertificates: " + zCheckforOverTheAirCertificates);
        boolean z = zIsExistBuildTags || zDoesSuperuserApkExist || zIsExistSUPath || zCheckDirPermissions || zCheckExecutingCommands || zCheckInstalledPackages || zCheckforOverTheAirCertificates;
        LOG.d(Constants.LOG_TAG, String.format("[checkDirPermissions] result: %s", Boolean.valueOf(z)));
        return z;
    }

    public boolean isRootedWithEmulator(Context context) {
        boolean zIsExistBuildTags = isExistBuildTags();
        boolean zDoesSuperuserApkExist = doesSuperuserApkExist();
        boolean zIsExistSUPath = isExistSUPath();
        boolean zCheckDirPermissions = checkDirPermissions();
        boolean zCheckExecutingCommands = checkExecutingCommands();
        boolean zCheckInstalledPackages = checkInstalledPackages(context);
        boolean zCheckforOverTheAirCertificates = checkforOverTheAirCertificates();
        boolean zIsRunningOnEmulator = isRunningOnEmulator();
        LOG.d(Constants.LOG_TAG, "check c1 = isExistBuildTags: " + zIsExistBuildTags);
        LOG.d(Constants.LOG_TAG, "check c2 = doesSuperuserApkExist: " + zDoesSuperuserApkExist);
        LOG.d(Constants.LOG_TAG, "check c3 = isExistSUPath: " + zIsExistSUPath);
        LOG.d(Constants.LOG_TAG, "check c4 = checkDirPermissions: " + zCheckDirPermissions);
        LOG.d(Constants.LOG_TAG, "check c5 = checkExecutingCommands: " + zCheckExecutingCommands);
        LOG.d(Constants.LOG_TAG, "check c6 = checkInstalledPackages: " + zCheckInstalledPackages);
        LOG.d(Constants.LOG_TAG, "check c7 = checkforOverTheAirCertificates: " + zCheckforOverTheAirCertificates);
        LOG.d(Constants.LOG_TAG, "check c8 = isRunningOnEmulator: " + zIsRunningOnEmulator);
        boolean z = zIsExistBuildTags || zDoesSuperuserApkExist || zIsExistSUPath || zCheckDirPermissions || zCheckExecutingCommands || zCheckInstalledPackages || zCheckforOverTheAirCertificates || zIsRunningOnEmulator;
        LOG.d(Constants.LOG_TAG, String.format("[checkDirPermissions] result: %s", Boolean.valueOf(z)));
        return z;
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    public boolean WhatisRooted(String str, Context context) {
        str.hashCode();
        byte b = -1;
        switch (str.hashCode()) {
            case -1907985550:
                if (str.equals("checkExecutingCommands")) {
                    b = 0;
                }
                break;
            case -1246113495:
                if (str.equals("isRunningOnEmulator")) {
                    b = 1;
                }
                break;
            case -1138518872:
                if (str.equals("doesSuperuserApkExist")) {
                    b = 2;
                }
                break;
            case -980521191:
                if (str.equals("checkGoogleSDK")) {
                    b = 3;
                }
                break;
            case -954015137:
                if (str.equals("checkInstalledPackages")) {
                    b = 4;
                }
                break;
            case -402001697:
                if (str.equals("checkDirPermissions")) {
                    b = 5;
                }
                break;
            case -241331244:
                if (str.equals("isExistSUPath")) {
                    b = 6;
                }
                break;
            case -140803153:
                if (str.equals("checkGeneric")) {
                    b = 7;
                }
                break;
            case 130543000:
                if (str.equals("simpleCheckBuild")) {
                    b = 8;
                }
                break;
            case 300975348:
                if (str.equals("simpleCheckQRREFPH")) {
                    b = 9;
                }
                break;
            case 533087147:
                if (str.equals("simpleCheckEmulator")) {
                    b = 10;
                }
                break;
            case 1378538378:
                if (str.equals("checkforOverTheAirCertificates")) {
                    b = MqttWireMessage.MESSAGE_TYPE_UNSUBACK;
                }
                break;
            case 1668619814:
                if (str.equals("simpleCheckSDKBF86")) {
                    b = MqttWireMessage.MESSAGE_TYPE_PINGREQ;
                }
                break;
            case 1885874746:
                if (str.equals("isExistBuildTags")) {
                    b = MqttWireMessage.MESSAGE_TYPE_PINGRESP;
                }
                break;
            case 1949527879:
                if (str.equals("checkGenymotion")) {
                    b = MqttWireMessage.MESSAGE_TYPE_DISCONNECT;
                }
                break;
        }
        switch (b) {
            case 0:
                return checkExecutingCommands();
            case 1:
                return isRunningOnEmulator();
            case 2:
                return doesSuperuserApkExist();
            case 3:
                return WhatisRunningOnEmulator(str);
            case 4:
                return checkInstalledPackages(context);
            case 5:
                return checkDirPermissions();
            case 6:
                return isExistSUPath();
            case 7:
                return WhatisRunningOnEmulator(str);
            case 8:
                return WhatisRunningOnEmulator(str);
            case 9:
                return WhatisRunningOnEmulator(str);
            case 10:
                return WhatisRunningOnEmulator(str);
            case 11:
                return checkforOverTheAirCertificates();
            case 12:
                return WhatisRunningOnEmulator(str);
            case 13:
                return isExistBuildTags();
            case 14:
                return WhatisRunningOnEmulator(str);
            default:
                LOG.e(Constants.LOG_TAG, String.format("[WhatisRooted] action: %s", str));
                return false;
        }
    }

    private boolean checkDirPermissions() {
        boolean z = false;
        for (String str : Constants.PATHS_THAT_SHOULD_NOT_BE_WRITABLE) {
            File file = new File(str);
            boolean z2 = file.exists() && file.canWrite();
            boolean z3 = str.equals("/data") && file.canRead();
            if (z2 || z3) {
                LOG.d(Constants.LOG_TAG, String.format("[checkDirPermissions] check [%s] => [isWritable:%s][isReadableData:%s]", str, Boolean.valueOf(z2), Boolean.valueOf(z3)));
                z = true;
            }
        }
        LOG.d(Constants.LOG_TAG, String.format("[checkDirPermissions] result: %s", Boolean.valueOf(z)));
        return z;
    }

    private boolean isExistBuildTags() {
        boolean z;
        try {
            String str = Constants.ANDROID_OS_BUILD_TAGS;
            z = str != null && str.contains("test-keys");
        } catch (Exception e) {
            LOG.e(Constants.LOG_TAG, String.format("[isExistBuildTags] Error: %s", e.getMessage()));
        }
        LOG.d(Constants.LOG_TAG, String.format("[isExistBuildTags] result: %s", Boolean.valueOf(z)));
        return z;
    }

    private boolean doesSuperuserApkExist() {
        boolean z = false;
        for (String str : Constants.SUPER_USER_APK_FILES) {
            if (new File(str).exists()) {
                LOG.d(Constants.LOG_TAG, String.format("[doesSuperuserApkExist] found SU apk: %s", str));
                z = true;
            }
        }
        LOG.d(Constants.LOG_TAG, String.format("[doesSuperuserApkExist] result: %s", Boolean.valueOf(z)));
        return z;
    }

    private boolean isExistSUPath() {
        boolean z = false;
        for (String str : (String[]) Constants.SU_PATHES.toArray(new String[0])) {
            if (new File(str + "su").exists()) {
                LOG.d(Constants.LOG_TAG, String.format("[isExistSUPath] binary [%s] detected!", str));
                z = true;
            }
        }
        LOG.d(Constants.LOG_TAG, String.format("[isExistSUPath] result: %s", Boolean.valueOf(z)));
        return z;
    }

    private boolean checkInstalledPackages(Context context) {
        Iterator<PackageInfo> it = context.getPackageManager().getInstalledPackages(0).iterator();
        int i = 0;
        while (it.hasNext()) {
            String str = it.next().packageName;
            if (Constants.BLACKLISTED_PACKAGES.contains(str)) {
                LOG.d(Constants.LOG_TAG, String.format("[checkInstalledPackages] Package [%s] found in BLACKLISTED_PACKAGES", str));
                return true;
            }
            if (Constants.ROOT_ONLY_APPLICATIONS.contains(str)) {
                LOG.d(Constants.LOG_TAG, String.format("[checkInstalledPackages] Package [%s] found in ROOT_ONLY_APPLICATIONS", str));
                i++;
            }
            if (Constants.CYDIA_SUBSTRATE_PACKAGE.equals(str)) {
                LOG.d(Constants.LOG_TAG, String.format("[checkInstalledPackages] Package [%s] found in CYDIA_SUBSTRATE_PACKAGE", str));
                i++;
            }
        }
        LOG.d(Constants.LOG_TAG, String.format("[checkInstalledPackages] count of root-only apps: %s", Integer.valueOf(i)));
        boolean z = i > 2;
        LOG.d(Constants.LOG_TAG, String.format("[checkInstalledPackages] result: %s", Boolean.valueOf(z)));
        return z;
    }

    private boolean checkforOverTheAirCertificates() {
        boolean zExists = new File(Constants.OTA_CERTIFICATES_PATH).exists();
        boolean z = !zExists;
        LOG.d(Constants.LOG_TAG, String.format("[checkforOverTheAirCertificates] exist: %s", Boolean.valueOf(zExists)));
        LOG.d(Constants.LOG_TAG, String.format("[checkforOverTheAirCertificates] result: %s", Boolean.valueOf(z)));
        return z;
    }

    private boolean checkExecutingCommands() {
        boolean zCanExecuteCommand = Utils.canExecuteCommand("/system/xbin/which su");
        boolean zCanExecuteCommand2 = Utils.canExecuteCommand("/system/bin/which su");
        boolean zCanExecuteCommand3 = Utils.canExecuteCommand("which su");
        boolean z = zCanExecuteCommand || zCanExecuteCommand2 || zCanExecuteCommand3;
        LOG.d(Constants.LOG_TAG, String.format("[checkExecutingCommands] result [%s] => [c1:%s][c2:%s][c3:%s]", Boolean.valueOf(z), Boolean.valueOf(zCanExecuteCommand), Boolean.valueOf(zCanExecuteCommand2), Boolean.valueOf(zCanExecuteCommand3)));
        return z;
    }

    public boolean isRunningOnEmulator() {
        Utils.getDeviceInfo();
        boolean z = Build.MODEL.contains("Emulator") || Build.MODEL.contains("Android SDK built for x86") || Build.BOARD.equals("QC_Reference_Phone") || Build.HOST.startsWith("Build");
        boolean zContains = Build.MANUFACTURER.contains("Genymotion");
        boolean z2 = Build.FINGERPRINT.startsWith("generic") || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"));
        boolean z3 = Build.MODEL.contains("google_sdk") || "google_sdk".equals(Build.PRODUCT);
        boolean z4 = z || zContains || z2 || z3;
        LOG.d(Constants.LOG_TAG, String.format("[isRunningOnEmulator] result [%s] => [simpleCheck:%s][checkGenymotion:%s][checkGeneric:%s][checkGoogleSDK:%s]", Boolean.valueOf(z4), Boolean.valueOf(z), Boolean.valueOf(zContains), Boolean.valueOf(z2), Boolean.valueOf(z3)));
        return z4;
    }

    /* JADX WARN: Code duplicated, block: B:47:0x00a9  */
    public boolean WhatisRunningOnEmulator(String str) {
        Utils.getDeviceInfo();
        str.hashCode();
        boolean z = true;
        switch (str) {
            case "checkGoogleSDK":
                if (!Build.MODEL.contains("google_sdk") && !"google_sdk".equals(Build.PRODUCT)) {
                    z = false;
                }
                return z;
            case "checkGeneric":
                if (!Build.FINGERPRINT.startsWith("generic") && (!Build.BRAND.startsWith("generic") || !Build.DEVICE.startsWith("generic"))) {
                    z = false;
                }
                return z;
            case "simpleCheckBuild":
                return Build.HOST.startsWith("Build");
            case "simpleCheckQRREFPH":
                return Build.BOARD.equals("QC_Reference_Phone");
            case "simpleCheckEmulator":
                return Build.MODEL.contains("Emulator");
            case "simpleCheckSDKBF86":
                return Build.MODEL.contains("Android SDK built for x86");
            case "checkGenymotion":
                return Build.MANUFACTURER.contains("Genymotion");
            default:
                return false;
        }
    }

    public JSONObject togetDeviceInfo() throws JSONException {
        Utils.getDeviceInfo();
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("DEVICE", Build.DEVICE);
        jSONObject.put("MODEL", Build.MODEL);
        jSONObject.put("MANUFACTURER", Build.MANUFACTURER);
        jSONObject.put("BRAND", Build.BRAND);
        jSONObject.put("BOARD", Build.BOARD);
        jSONObject.put("HARDWARE", Build.HARDWARE);
        jSONObject.put("PRODUCT", Build.PRODUCT);
        jSONObject.put("FINGERPRINT", Build.FINGERPRINT);
        jSONObject.put("HOST", Build.HOST);
        jSONObject.put("USER", Build.USER);
        jSONObject.put("OSNAME", System.getProperty("os.name"));
        jSONObject.put("OSVERSION", System.getProperty("os.version"));
        jSONObject.put("V.INCREMENTAL", Build.VERSION.INCREMENTAL);
        jSONObject.put("V.RELEASE", Build.VERSION.RELEASE);
        jSONObject.put("V.SDK_INT", Build.VERSION.SDK_INT);
        return jSONObject;
    }
}
