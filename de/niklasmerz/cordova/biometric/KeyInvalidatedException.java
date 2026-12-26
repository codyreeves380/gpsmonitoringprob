package de.niklasmerz.cordova.biometric;

/* JADX INFO: loaded from: classes.dex */
class KeyInvalidatedException extends CryptoException {
    KeyInvalidatedException() {
        super(PluginError.BIOMETRIC_NO_SECRET_FOUND);
    }
}
