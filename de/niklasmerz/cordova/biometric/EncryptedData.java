package de.niklasmerz.cordova.biometric;

import android.content.Context;
import android.preference.PreferenceManager;
import android.util.Base64;

/* JADX INFO: loaded from: classes.dex */
class EncryptedData {
    private static final String CIPHERTEXT_KEY_NAME = "__biometric-aio-ciphertext";
    private static final String IV_KEY_NAME = "__biometric-aio-iv";
    private byte[] ciphertext;
    private byte[] initializationVector;

    EncryptedData(byte[] bArr, byte[] bArr2) {
        this.ciphertext = bArr;
        this.initializationVector = bArr2;
    }

    static byte[] loadInitializationVector(Context context) throws CryptoException {
        return load(IV_KEY_NAME, context);
    }

    static byte[] loadCiphertext(Context context) throws CryptoException {
        return load(CIPHERTEXT_KEY_NAME, context);
    }

    void save(Context context) {
        save(IV_KEY_NAME, this.initializationVector, context);
        save(CIPHERTEXT_KEY_NAME, this.ciphertext, context);
    }

    private void save(String str, byte[] bArr, Context context) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putString(str, Base64.encodeToString(bArr, 0)).apply();
    }

    private static byte[] load(String str, Context context) throws CryptoException {
        String string = PreferenceManager.getDefaultSharedPreferences(context).getString(str, null);
        if (string == null) {
            throw new CryptoException(PluginError.BIOMETRIC_NO_SECRET_FOUND);
        }
        return Base64.decode(string, 0);
    }
}
