package de.cyberkatze.iroot;

import android.content.Context;
import androidx.core.view.MotionEventCompat;
import com.scottyab.rootbeer.RootBeer;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.LOG;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class IRoot extends CordovaPlugin {
    private final String ERROR_UNKNOWN_ACTION = "Unknown action";
    private InternalRootDetection internalRootDetection = new InternalRootDetection();

    @Override // org.apache.cordova.CordovaPlugin
    public boolean execute(final String str, final JSONArray jSONArray, final CallbackContext callbackContext) throws JSONException {
        CordovaActions.Action action = CordovaActions.Action.get(str);
        if (action == null) {
            this.f5cordova.getActivity().runOnUiThread(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.1
                @Override // java.lang.Runnable
                public void run() {
                    LOG.e(Constants.LOG_TAG, "Unknown action");
                    callbackContext.sendPluginResult(new PluginResult(PluginResult.Status.ERROR, "Unknown action"));
                }
            });
            return false;
        }
        switch (AnonymousClass9.$SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[action.ordinal()]) {
            case 1:
                this.f5cordova.getThreadPool().execute(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.2
                    @Override // java.lang.Runnable
                    public void run() {
                        PluginResult pluginResult;
                        try {
                            pluginResult = IRoot.this.checkIsRooted(jSONArray, callbackContext);
                        } catch (Exception e) {
                            pluginResult = new PluginResult(PluginResult.Status.ERROR, e.toString());
                        }
                        callbackContext.sendPluginResult(pluginResult);
                    }
                });
                return true;
            case 2:
                this.f5cordova.getThreadPool().execute(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.3
                    @Override // java.lang.Runnable
                    public void run() {
                        PluginResult pluginResult;
                        try {
                            pluginResult = IRoot.this.checkIsRootedWithBusyBox(jSONArray, callbackContext);
                        } catch (Exception e) {
                            pluginResult = new PluginResult(PluginResult.Status.ERROR, e.toString());
                        }
                        callbackContext.sendPluginResult(pluginResult);
                    }
                });
                return true;
            case 3:
                this.f5cordova.getThreadPool().execute(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.4
                    @Override // java.lang.Runnable
                    public void run() {
                        PluginResult pluginResult;
                        try {
                            pluginResult = IRoot.this.checkIsRootedWithEmulator(jSONArray, callbackContext);
                        } catch (Exception e) {
                            pluginResult = new PluginResult(PluginResult.Status.ERROR, e.toString());
                        }
                        callbackContext.sendPluginResult(pluginResult);
                    }
                });
                return true;
            case 4:
                this.f5cordova.getThreadPool().execute(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.5
                    @Override // java.lang.Runnable
                    public void run() {
                        PluginResult pluginResult;
                        try {
                            pluginResult = IRoot.this.checkIsRootedWithBusyBoxWithEmulator(jSONArray, callbackContext);
                        } catch (Exception e) {
                            pluginResult = new PluginResult(PluginResult.Status.ERROR, e.toString());
                        }
                        callbackContext.sendPluginResult(pluginResult);
                    }
                });
                return true;
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 16:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case 24:
            case 25:
            case MotionEventCompat.AXIS_SCROLL /* 26 */:
            case MotionEventCompat.AXIS_RELATIVE_X /* 27 */:
            case MotionEventCompat.AXIS_RELATIVE_Y /* 28 */:
            case 29:
            case 30:
                this.f5cordova.getThreadPool().execute(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.6
                    @Override // java.lang.Runnable
                    public void run() {
                        PluginResult pluginResult;
                        try {
                            pluginResult = IRoot.this.WhatIsRooted(jSONArray, callbackContext, str);
                        } catch (Exception e) {
                            pluginResult = new PluginResult(PluginResult.Status.ERROR, e.toString());
                        }
                        callbackContext.sendPluginResult(pluginResult);
                    }
                });
                return true;
            case 31:
                this.f5cordova.getThreadPool().execute(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.7
                    @Override // java.lang.Runnable
                    public void run() {
                        PluginResult pluginResult;
                        try {
                            pluginResult = IRoot.this.togetDeviceInfo(jSONArray, callbackContext);
                        } catch (Exception e) {
                            pluginResult = new PluginResult(PluginResult.Status.ERROR, e.toString());
                        }
                        callbackContext.sendPluginResult(pluginResult);
                    }
                });
                return true;
            default:
                this.f5cordova.getActivity().runOnUiThread(new Runnable() { // from class: de.cyberkatze.iroot.IRoot.8
                    @Override // java.lang.Runnable
                    public void run() {
                        LOG.e(Constants.LOG_TAG, "Unknown action");
                        callbackContext.sendPluginResult(new PluginResult(PluginResult.Status.ERROR, "Unknown action"));
                    }
                });
                return false;
        }
    }

    /* JADX INFO: renamed from: de.cyberkatze.iroot.IRoot$9, reason: invalid class name */
    static /* synthetic */ class AnonymousClass9 {
        static final /* synthetic */ int[] $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action;

        static {
            int[] iArr = new int[CordovaActions.Action.values().length];
            $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action = iArr;
            try {
                iArr[CordovaActions.Action.ACTION_IS_ROOTED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_IS_ROOTED_WITH_BUSY_BOX.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_IS_ROOTED_WITH_EMULATOR.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_IS_ROOTED_WITH_BUSY_BOX_WITH_EMULATOR.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_DETECTROOTMANAGEMENTAPPS.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_DETECTPOTENTIALLYDANGEROUSAPPS.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_DETECTTESTKEYS.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKFORBUSYBOXBINARY.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKFORSUBINARY.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKSUEXISTS.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKFORRWPATHS.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKFORDANGEROUSPROPS.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKFORROOTNATIVE.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_DETECTROOTCLOAKINGAPPS.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_ISSELINUXFLAGINENABLED.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_ISEXISTBUILDTAGS.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_DOESSUPERUSERAPKEXIST.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_ISEXISTSUPATH.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKDIRPERMISSIONS.ordinal()] = 19;
            } catch (NoSuchFieldError unused19) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKEXECUTINGCOMMANDS.ordinal()] = 20;
            } catch (NoSuchFieldError unused20) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKINSTALLEDPACKAGES.ordinal()] = 21;
            } catch (NoSuchFieldError unused21) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKFOROVERTHEAIRCERTIFICATES.ordinal()] = 22;
            } catch (NoSuchFieldError unused22) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_ISRUNNINGONEMULATOR.ordinal()] = 23;
            } catch (NoSuchFieldError unused23) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_SIMPLECHECKEMULATOR.ordinal()] = 24;
            } catch (NoSuchFieldError unused24) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_SIMPLECHECKSDKBF86.ordinal()] = 25;
            } catch (NoSuchFieldError unused25) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_SIMPLECHECKQRREFPH.ordinal()] = 26;
            } catch (NoSuchFieldError unused26) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_SIMPLECHECKBUILD.ordinal()] = 27;
            } catch (NoSuchFieldError unused27) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKGENYMOTION.ordinal()] = 28;
            } catch (NoSuchFieldError unused28) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKGENERIC.ordinal()] = 29;
            } catch (NoSuchFieldError unused29) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_CHECKGOOGLESDK.ordinal()] = 30;
            } catch (NoSuchFieldError unused30) {
            }
            try {
                $SwitchMap$de$cyberkatze$iroot$CordovaActions$Action[CordovaActions.Action.ACTION_TOGETDEVICEINFO.ordinal()] = 31;
            } catch (NoSuchFieldError unused31) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:39:0x008c  */
    public PluginResult WhatIsRooted(JSONArray jSONArray, CallbackContext callbackContext, String str) {
        boolean zDetectRootManagementApps;
        try {
            Context applicationContext = this.f5cordova.getActivity().getApplicationContext();
            RootBeer rootBeer = new RootBeer(applicationContext);
            switch (str) {
                case "detectRootManagementApps":
                    zDetectRootManagementApps = rootBeer.detectRootManagementApps();
                    break;
                case "detectPotentiallyDangerousApps":
                    zDetectRootManagementApps = rootBeer.detectPotentiallyDangerousApps();
                    break;
                case "detectTestKeys":
                    zDetectRootManagementApps = rootBeer.detectTestKeys();
                    break;
                case "checkForBusyBoxBinary":
                    zDetectRootManagementApps = rootBeer.checkForBusyBoxBinary();
                    break;
                case "checkForSuBinary":
                    zDetectRootManagementApps = rootBeer.checkForSuBinary();
                    break;
                case "checkSuExists":
                    zDetectRootManagementApps = rootBeer.checkSuExists();
                    break;
                case "checkForRWPaths":
                    zDetectRootManagementApps = rootBeer.checkForRWPaths();
                    break;
                case "checkForDangerousProps":
                    zDetectRootManagementApps = rootBeer.checkForDangerousProps();
                    break;
                case "checkForRootNative":
                    zDetectRootManagementApps = rootBeer.checkForRootNative();
                    break;
                case "detectRootCloakingApps":
                    zDetectRootManagementApps = rootBeer.detectRootCloakingApps();
                    break;
                case "isSelinuxFlagInEnabled":
                    zDetectRootManagementApps = Utils.isSelinuxFlagInEnabled();
                    break;
                default:
                    zDetectRootManagementApps = this.internalRootDetection.WhatisRooted(str, applicationContext);
                    break;
            }
            LOG.e(Constants.LOG_TAG, "[WhatIsRooted] " + str + ": " + zDetectRootManagementApps);
            return new PluginResult(PluginResult.Status.OK, zDetectRootManagementApps);
        } catch (Exception e) {
            return Utils.getPluginResultError("WhatIsRooted", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public PluginResult togetDeviceInfo(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            this.f5cordova.getActivity().getApplicationContext();
            JSONObject jSONObject = this.internalRootDetection.togetDeviceInfo();
            LOG.e(Constants.LOG_TAG, "[togetDeviceInfo] MyDeviceInfo: " + jSONObject.toString());
            return new PluginResult(PluginResult.Status.OK, jSONObject);
        } catch (Exception e) {
            return Utils.getPluginResultError("MyDeviceInfo", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public PluginResult checkIsRooted(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Context applicationContext = this.f5cordova.getActivity().getApplicationContext();
            boolean zIsRooted = new RootBeer(applicationContext).isRooted();
            boolean zIsRooted2 = this.internalRootDetection.isRooted(applicationContext);
            LOG.d(Constants.LOG_TAG, "[checkIsRooted] checkRootBeer: " + zIsRooted);
            LOG.d(Constants.LOG_TAG, "[checkIsRooted] checkInternal: " + zIsRooted2);
            return new PluginResult(PluginResult.Status.OK, zIsRooted || zIsRooted2);
        } catch (Exception e) {
            return Utils.getPluginResultError("checkIsRooted", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public PluginResult checkIsRootedWithBusyBox(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Context applicationContext = this.f5cordova.getActivity().getApplicationContext();
            boolean zIsRootedWithBusyBoxCheck = new RootBeer(applicationContext).isRootedWithBusyBoxCheck();
            boolean zIsRooted = this.internalRootDetection.isRooted(applicationContext);
            LOG.d(Constants.LOG_TAG, "[checkIsRootedWithBusyBox] checkRootBeer: " + zIsRootedWithBusyBoxCheck);
            LOG.d(Constants.LOG_TAG, "[checkIsRootedWithBusyBox] checkInternal: " + zIsRooted);
            return new PluginResult(PluginResult.Status.OK, zIsRootedWithBusyBoxCheck || zIsRooted);
        } catch (Exception e) {
            return Utils.getPluginResultError("checkIsRootedWithBusyBox", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public PluginResult checkIsRootedWithEmulator(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Context applicationContext = this.f5cordova.getActivity().getApplicationContext();
            boolean zIsRooted = new RootBeer(applicationContext).isRooted();
            boolean zIsRootedWithEmulator = this.internalRootDetection.isRootedWithEmulator(applicationContext);
            LOG.d(Constants.LOG_TAG, "[checkIsRootedWithEmulator] checkRootBeer: " + zIsRooted);
            LOG.d(Constants.LOG_TAG, "[checkIsRootedWithEmulator] checkInternal: " + zIsRootedWithEmulator);
            return new PluginResult(PluginResult.Status.OK, zIsRooted || zIsRootedWithEmulator);
        } catch (Exception e) {
            return Utils.getPluginResultError("checkIsRootedWithEmulator", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public PluginResult checkIsRootedWithBusyBoxWithEmulator(JSONArray jSONArray, CallbackContext callbackContext) {
        try {
            Context applicationContext = this.f5cordova.getActivity().getApplicationContext();
            boolean zIsRootedWithBusyBoxCheck = new RootBeer(applicationContext).isRootedWithBusyBoxCheck();
            boolean zIsRootedWithEmulator = this.internalRootDetection.isRootedWithEmulator(applicationContext);
            LOG.d(Constants.LOG_TAG, "[checkIsRootedWithBusyBoxWithEmulator] checkRootBeer: " + zIsRootedWithBusyBoxCheck);
            LOG.d(Constants.LOG_TAG, "[checkIsRootedWithBusyBoxWithEmulator] checkInternal: " + zIsRootedWithEmulator);
            return new PluginResult(PluginResult.Status.OK, zIsRootedWithBusyBoxCheck || zIsRootedWithEmulator);
        } catch (Exception e) {
            return Utils.getPluginResultError("checkIsRootedWithBusyBoxWithEmulator", e);
        }
    }
}
