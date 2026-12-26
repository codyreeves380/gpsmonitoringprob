package de.niklasmerz.cordova.biometric;

import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class BiometricActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_CONFIRM_DEVICE_CREDENTIALS = 2;
    private static final String SECRET_KEY = "__aio_secret_key";
    private BiometricPrompt.AuthenticationCallback mAuthenticationCallback = new BiometricPrompt.AuthenticationCallback() { // from class: de.niklasmerz.cordova.biometric.BiometricActivity.1
        @Override // androidx.biometric.BiometricPrompt.AuthenticationCallback
        public void onAuthenticationError(int i, CharSequence charSequence) {
            super.onAuthenticationError(i, charSequence);
            BiometricActivity.this.onError(i, charSequence);
        }

        @Override // androidx.biometric.BiometricPrompt.AuthenticationCallback
        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult authenticationResult) {
            super.onAuthenticationSucceeded(authenticationResult);
            try {
                BiometricActivity.this.finishWithSuccess(authenticationResult.getCryptoObject());
            } catch (CryptoException e) {
                BiometricActivity.this.finishWithError(e);
            }
        }

        @Override // androidx.biometric.BiometricPrompt.AuthenticationCallback
        public void onAuthenticationFailed() {
            super.onAuthenticationFailed();
        }
    };
    private BiometricPrompt mBiometricPrompt;
    private CryptographyManager mCryptographyManager;
    private PromptInfo mPromptInfo;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setTitle((CharSequence) null);
        setContentView(getResources().getIdentifier("biometric_activity", "layout", getPackageName()));
        if (bundle != null) {
            return;
        }
        this.mCryptographyManager = new CryptographyManagerImpl();
        this.mPromptInfo = new PromptInfo.Builder(getIntent().getExtras()).build();
        final Handler handler = new Handler(Looper.getMainLooper());
        this.mBiometricPrompt = new BiometricPrompt(this, new Executor() { // from class: de.niklasmerz.cordova.biometric.BiometricActivity$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Executor
            public final void execute(Runnable runnable) {
                handler.post(runnable);
            }
        }, this.mAuthenticationCallback);
        try {
            authenticate();
        } catch (CryptoException e) {
            finishWithError(e);
        } catch (Exception e2) {
            finishWithError(PluginError.BIOMETRIC_UNKNOWN_ERROR, e2.getMessage());
        }
    }

    /* JADX INFO: renamed from: de.niklasmerz.cordova.biometric.BiometricActivity$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$de$niklasmerz$cordova$biometric$BiometricActivityType;

        static {
            int[] iArr = new int[BiometricActivityType.values().length];
            $SwitchMap$de$niklasmerz$cordova$biometric$BiometricActivityType = iArr;
            try {
                iArr[BiometricActivityType.JUST_AUTHENTICATE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$de$niklasmerz$cordova$biometric$BiometricActivityType[BiometricActivityType.REGISTER_SECRET.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$de$niklasmerz$cordova$biometric$BiometricActivityType[BiometricActivityType.LOAD_SECRET.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private void authenticate() throws CryptoException {
        int i = AnonymousClass2.$SwitchMap$de$niklasmerz$cordova$biometric$BiometricActivityType[this.mPromptInfo.getType().ordinal()];
        if (i == 1) {
            justAuthenticate();
        } else if (i == 2) {
            authenticateToEncrypt(this.mPromptInfo.invalidateOnEnrollment());
        } else {
            if (i == 3) {
                authenticateToDecrypt();
                return;
            }
            throw new CryptoException(PluginError.BIOMETRIC_ARGS_PARSING_FAILED);
        }
    }

    private void authenticateToEncrypt(boolean z) throws CryptoException {
        if (this.mPromptInfo.getSecret() == null) {
            throw new CryptoException(PluginError.BIOMETRIC_ARGS_PARSING_FAILED);
        }
        this.mBiometricPrompt.authenticate(createPromptInfo(), new BiometricPrompt.CryptoObject(this.mCryptographyManager.getInitializedCipherForEncryption(SECRET_KEY, z, this)));
    }

    private void justAuthenticate() {
        this.mBiometricPrompt.authenticate(createPromptInfo());
    }

    private void authenticateToDecrypt() throws CryptoException {
        this.mBiometricPrompt.authenticate(createPromptInfo(), new BiometricPrompt.CryptoObject(this.mCryptographyManager.getInitializedCipherForDecryption(SECRET_KEY, EncryptedData.loadInitializationVector(this), this)));
    }

    private BiometricPrompt.PromptInfo createPromptInfo() {
        BiometricPrompt.PromptInfo.Builder description = new BiometricPrompt.PromptInfo.Builder().setTitle(this.mPromptInfo.getTitle()).setSubtitle(this.mPromptInfo.getSubtitle()).setConfirmationRequired(this.mPromptInfo.getConfirmationRequired()).setDescription(this.mPromptInfo.getDescription());
        if (this.mPromptInfo.isDeviceCredentialAllowed() && this.mPromptInfo.getType() == BiometricActivityType.JUST_AUTHENTICATE && Build.VERSION.SDK_INT <= 28) {
            description.setDeviceCredentialAllowed(true);
        } else {
            description.setNegativeButtonText(this.mPromptInfo.getCancelButtonTitle());
        }
        return description.build();
    }

    private void showAuthenticationScreen() {
        KeyguardManager keyguardManager = (KeyguardManager) ContextCompat.getSystemService(this, KeyguardManager.class);
        if (keyguardManager != null) {
            if (keyguardManager.isKeyguardSecure()) {
                startActivityForResult(keyguardManager.createConfirmDeviceCredentialIntent(this.mPromptInfo.getTitle(), this.mPromptInfo.getDescription()), 2);
            } else {
                finishWithError(PluginError.BIOMETRIC_SCREEN_GUARD_UNSECURED);
            }
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 2) {
            if (i2 == -1) {
                finishWithSuccess();
            } else {
                finishWithError(PluginError.BIOMETRIC_PIN_OR_PATTERN_DISMISSED);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onError(int i, CharSequence charSequence) {
        if (i != 5) {
            if (i == 7) {
                finishWithError(PluginError.BIOMETRIC_LOCKED_OUT.getValue(), charSequence.toString());
                return;
            }
            if (i == 13) {
                if (Build.VERSION.SDK_INT > 28 && this.mPromptInfo.isDeviceCredentialAllowed()) {
                    showAuthenticationScreen();
                    return;
                } else {
                    finishWithError(PluginError.BIOMETRIC_DISMISSED);
                    return;
                }
            }
            if (i == 9) {
                finishWithError(PluginError.BIOMETRIC_LOCKED_OUT_PERMANENT.getValue(), charSequence.toString());
                return;
            } else if (i != 10) {
                finishWithError(i, charSequence.toString());
                return;
            }
        }
        finishWithError(PluginError.BIOMETRIC_DISMISSED);
    }

    private void finishWithSuccess() {
        setResult(-1);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:12:0x0021  */
    /* JADX WARN: Code duplicated, block: B:13:0x0025  */
    public void finishWithSuccess(BiometricPrompt.CryptoObject cryptoObject) throws CryptoException {
        Intent decryptedIntent;
        int i = AnonymousClass2.$SwitchMap$de$niklasmerz$cordova$biometric$BiometricActivityType[this.mPromptInfo.getType().ordinal()];
        if (i == 2) {
            encrypt(cryptoObject);
        } else {
            if (i == 3) {
                decryptedIntent = getDecryptedIntent(cryptoObject);
            }
            if (decryptedIntent == null) {
                setResult(-1);
            } else {
                setResult(-1, decryptedIntent);
            }
            finish();
        }
        decryptedIntent = null;
        if (decryptedIntent == null) {
            setResult(-1);
        } else {
            setResult(-1, decryptedIntent);
        }
        finish();
    }

    private void encrypt(BiometricPrompt.CryptoObject cryptoObject) throws CryptoException {
        this.mCryptographyManager.encryptData(this.mPromptInfo.getSecret(), cryptoObject.getCipher()).save(this);
    }

    private Intent getDecryptedIntent(BiometricPrompt.CryptoObject cryptoObject) throws CryptoException {
        String strDecryptData = this.mCryptographyManager.decryptData(EncryptedData.loadCiphertext(this), cryptoObject.getCipher());
        if (strDecryptData == null) {
            return null;
        }
        Intent intent = new Intent();
        intent.putExtra("secret", strDecryptData);
        return intent;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finishWithError(CryptoException cryptoException) {
        finishWithError(cryptoException.getError().getValue(), cryptoException.getMessage());
    }

    private void finishWithError(PluginError pluginError) {
        finishWithError(pluginError.getValue(), pluginError.getMessage());
    }

    private void finishWithError(PluginError pluginError, String str) {
        finishWithError(pluginError.getValue(), str);
    }

    private void finishWithError(int i, String str) {
        Intent intent = new Intent();
        intent.putExtra("code", i);
        intent.putExtra("message", str);
        setResult(0, intent);
        finish();
    }
}
