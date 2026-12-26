package de.cyberkatze.iroot;

import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class CordovaActions {

    public enum Action {
        ACTION_IS_ROOTED("isRooted"),
        ACTION_IS_ROOTED_WITH_BUSY_BOX("isRootedWithBusyBox"),
        ACTION_DETECTROOTMANAGEMENTAPPS("detectRootManagementApps"),
        ACTION_DETECTPOTENTIALLYDANGEROUSAPPS("detectPotentiallyDangerousApps"),
        ACTION_DETECTTESTKEYS("detectTestKeys"),
        ACTION_CHECKFORBUSYBOXBINARY("checkForBusyBoxBinary"),
        ACTION_CHECKFORSUBINARY("checkForSuBinary"),
        ACTION_CHECKSUEXISTS("checkSuExists"),
        ACTION_CHECKFORRWPATHS("checkForRWPaths"),
        ACTION_CHECKFORDANGEROUSPROPS("checkForDangerousProps"),
        ACTION_CHECKFORROOTNATIVE("checkForRootNative"),
        ACTION_DETECTROOTCLOAKINGAPPS("detectRootCloakingApps"),
        ACTION_ISSELINUXFLAGINENABLED("isSelinuxFlagInEnabled"),
        ACTION_ISEXISTBUILDTAGS("isExistBuildTags"),
        ACTION_DOESSUPERUSERAPKEXIST("doesSuperuserApkExist"),
        ACTION_ISEXISTSUPATH("isExistSUPath"),
        ACTION_CHECKDIRPERMISSIONS("checkDirPermissions"),
        ACTION_CHECKEXECUTINGCOMMANDS("checkExecutingCommands"),
        ACTION_CHECKINSTALLEDPACKAGES("checkInstalledPackages"),
        ACTION_CHECKFOROVERTHEAIRCERTIFICATES("checkforOverTheAirCertificates"),
        ACTION_ISRUNNINGONEMULATOR("isRunningOnEmulator"),
        ACTION_SIMPLECHECKEMULATOR("simpleCheckEmulator"),
        ACTION_SIMPLECHECKSDKBF86("simpleCheckSDKBF86"),
        ACTION_SIMPLECHECKQRREFPH("simpleCheckQRREFPH"),
        ACTION_SIMPLECHECKBUILD("simpleCheckBuild"),
        ACTION_CHECKGENYMOTION("checkGenymotion"),
        ACTION_CHECKGENERIC("checkGeneric"),
        ACTION_CHECKGOOGLESDK("checkGoogleSDK"),
        ACTION_TOGETDEVICEINFO("togetDeviceInfo"),
        ACTION_IS_ROOTED_WITH_EMULATOR("isRootedWithEmulator"),
        ACTION_IS_ROOTED_WITH_BUSY_BOX_WITH_EMULATOR("isRootedWithBusyBoxWithEmulator");

        private static final Map<String, Action> lookup = new HashMap();
        private final String name;

        static {
            for (Action action : values()) {
                lookup.put(action.getName(), action);
            }
        }

        Action(String str) {
            this.name = str;
        }

        public String getName() {
            return this.name;
        }

        public static Action get(String str) {
            return lookup.get(str);
        }
    }
}
