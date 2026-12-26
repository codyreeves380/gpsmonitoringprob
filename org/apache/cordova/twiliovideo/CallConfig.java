package org.apache.cordova.twiliovideo;

import java.io.Serializable;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class CallConfig implements Serializable {
    private static final String DISABLE_BACK_BUTTON = "disableBackButton";
    private static final String HANDLE_ERROR_IN_APP = "handleErrorInApp";
    private static final String HANG_UP_IN_APP = "hangUpInApp";
    private static final String PRIMARY_COLOR_PROP = "primaryColor";
    private static final String SECONDARY_COLOR_PROP = "secondaryColor";
    private static final String i18n_ACCEPT_DEF_TEXT = "Accept";
    private static final String i18n_ACCEPT_PROP = "i18nAccept";
    private static final String i18n_CONNECTION_ERROR_DEF_TEXT = "It was not possible to join the room";
    private static final String i18n_CONNECTION_ERROR_PROP = "i18nConnectionError";
    private static final String i18n_DISCONNECTED_WITH_ERROR_DEF_TEXT = "Disconnected";
    private static final String i18n_DISCONNECTED_WITH_ERROR_PROP = "i18nDisconnectedWithError";
    private boolean disableBackButton;
    private boolean handleErrorInApp;
    private boolean hangUpInApp;
    private String i18nAccept;
    private String i18nConnectionError;
    private String i18nDisconnectedWithError;
    private String primaryColorHex;
    private String secondaryColorHex;

    public void parse(JSONObject jSONObject) {
        if (jSONObject == null) {
            return;
        }
        this.primaryColorHex = jSONObject.optString(PRIMARY_COLOR_PROP, null);
        this.secondaryColorHex = jSONObject.optString(SECONDARY_COLOR_PROP, null);
        String strOptString = jSONObject.optString(i18n_CONNECTION_ERROR_PROP, null);
        this.i18nConnectionError = strOptString;
        if (strOptString == null) {
            this.i18nConnectionError = i18n_CONNECTION_ERROR_DEF_TEXT;
        }
        String strOptString2 = jSONObject.optString(i18n_DISCONNECTED_WITH_ERROR_PROP, null);
        this.i18nDisconnectedWithError = strOptString2;
        if (strOptString2 == null) {
            this.i18nDisconnectedWithError = i18n_DISCONNECTED_WITH_ERROR_DEF_TEXT;
        }
        String strOptString3 = jSONObject.optString(i18n_ACCEPT_PROP, null);
        this.i18nAccept = strOptString3;
        if (strOptString3 == null) {
            this.i18nAccept = i18n_ACCEPT_DEF_TEXT;
        }
        this.handleErrorInApp = jSONObject.optBoolean(HANDLE_ERROR_IN_APP, false);
        this.hangUpInApp = jSONObject.optBoolean(HANG_UP_IN_APP, false);
        this.disableBackButton = jSONObject.optBoolean(DISABLE_BACK_BUTTON, false);
    }

    public String getPrimaryColorHex() {
        return this.primaryColorHex;
    }

    public String getSecondaryColorHex() {
        return this.secondaryColorHex;
    }

    public String getI18nConnectionError() {
        return this.i18nConnectionError;
    }

    public String getI18nDisconnectedWithError() {
        return this.i18nDisconnectedWithError;
    }

    public String getI18nAccept() {
        return this.i18nAccept;
    }

    public boolean isHandleErrorInApp() {
        return this.handleErrorInApp;
    }

    public boolean isHangUpInApp() {
        return this.hangUpInApp;
    }

    public boolean isDisableBackButton() {
        return this.disableBackButton;
    }
}
