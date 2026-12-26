package de.niklasmerz.cordova.biometric;

import android.os.Bundle;
import org.json.JSONArray;

/* JADX INFO: loaded from: classes.dex */
class PromptInfo {
    private static final String BIOMETRIC_ACTIVITY_TYPE = "biometricActivityType";
    private static final String CANCEL_BUTTON_TITLE = "cancelButtonTitle";
    private static final String CONFIRMATION_REQUIRED = "confirmationRequired";
    private static final String DESCRIPTION = "description";
    private static final String DISABLE_BACKUP = "disableBackup";
    private static final String FALLBACK_BUTTON_TITLE = "fallbackButtonTitle";
    private static final String INVALIDATE_ON_ENROLLMENT = "invalidateOnEnrollment";
    private static final String SECRET = "secret";
    static final String SECRET_EXTRA = "secret";
    private static final String SUBTITLE = "subtitle";
    private static final String TITLE = "title";
    private Bundle bundle = new Bundle();

    PromptInfo() {
    }

    Bundle getBundle() {
        return this.bundle;
    }

    String getTitle() {
        return this.bundle.getString(TITLE);
    }

    String getSubtitle() {
        return this.bundle.getString(SUBTITLE);
    }

    String getDescription() {
        return this.bundle.getString(DESCRIPTION);
    }

    boolean isDeviceCredentialAllowed() {
        return !this.bundle.getBoolean(DISABLE_BACKUP);
    }

    String getFallbackButtonTitle() {
        return this.bundle.getString(FALLBACK_BUTTON_TITLE);
    }

    String getCancelButtonTitle() {
        return this.bundle.getString(CANCEL_BUTTON_TITLE);
    }

    boolean getConfirmationRequired() {
        return this.bundle.getBoolean(CONFIRMATION_REQUIRED);
    }

    String getSecret() {
        return this.bundle.getString("secret");
    }

    boolean invalidateOnEnrollment() {
        return this.bundle.getBoolean(INVALIDATE_ON_ENROLLMENT);
    }

    BiometricActivityType getType() {
        return BiometricActivityType.fromValue(this.bundle.getInt(BIOMETRIC_ACTIVITY_TYPE));
    }

    public static final class Builder {
        private static final String TAG = "PromptInfo.Builder";
        private Bundle bundle;
        private String title;
        private boolean disableBackup = false;
        private String subtitle = null;
        private String description = null;
        private String fallbackButtonTitle = "Use backup";
        private String cancelButtonTitle = "Cancel";
        private boolean confirmationRequired = true;
        private boolean invalidateOnEnrollment = false;
        private String secret = null;
        private BiometricActivityType type = null;

        Builder(String str) {
            if (str == null) {
                this.title = "Biometric Sign On";
                return;
            }
            this.title = str + " Biometric Sign On";
        }

        Builder(Bundle bundle) {
            this.bundle = bundle;
        }

        public PromptInfo build() {
            PromptInfo promptInfo = new PromptInfo();
            Bundle bundle = this.bundle;
            if (bundle != null) {
                promptInfo.bundle = bundle;
                return promptInfo;
            }
            Bundle bundle2 = new Bundle();
            bundle2.putString(PromptInfo.SUBTITLE, this.subtitle);
            bundle2.putString(PromptInfo.TITLE, this.title);
            bundle2.putString(PromptInfo.DESCRIPTION, this.description);
            bundle2.putString(PromptInfo.FALLBACK_BUTTON_TITLE, this.fallbackButtonTitle);
            bundle2.putString(PromptInfo.CANCEL_BUTTON_TITLE, this.cancelButtonTitle);
            bundle2.putString("secret", this.secret);
            bundle2.putBoolean(PromptInfo.DISABLE_BACKUP, this.disableBackup);
            bundle2.putBoolean(PromptInfo.CONFIRMATION_REQUIRED, this.confirmationRequired);
            bundle2.putBoolean(PromptInfo.INVALIDATE_ON_ENROLLMENT, this.invalidateOnEnrollment);
            bundle2.putInt(PromptInfo.BIOMETRIC_ACTIVITY_TYPE, this.type.getValue());
            promptInfo.bundle = bundle2;
            return promptInfo;
        }

        void parseArgs(JSONArray jSONArray, BiometricActivityType biometricActivityType) {
            this.type = biometricActivityType;
            Args args = new Args(jSONArray);
            this.disableBackup = args.getBoolean(PromptInfo.DISABLE_BACKUP, Boolean.valueOf(this.disableBackup)).booleanValue();
            this.title = args.getString(PromptInfo.TITLE, this.title);
            this.subtitle = args.getString(PromptInfo.SUBTITLE, this.subtitle);
            this.description = args.getString(PromptInfo.DESCRIPTION, this.description);
            this.fallbackButtonTitle = args.getString(PromptInfo.FALLBACK_BUTTON_TITLE, "Use Backup");
            this.cancelButtonTitle = args.getString(PromptInfo.CANCEL_BUTTON_TITLE, "Cancel");
            this.confirmationRequired = args.getBoolean(PromptInfo.CONFIRMATION_REQUIRED, Boolean.valueOf(this.confirmationRequired)).booleanValue();
            this.invalidateOnEnrollment = args.getBoolean(PromptInfo.INVALIDATE_ON_ENROLLMENT, false).booleanValue();
            this.secret = args.getString("secret", null);
        }
    }
}
