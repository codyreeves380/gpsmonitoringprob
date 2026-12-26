package de.niklasmerz.cordova.biometric;

/* JADX INFO: loaded from: classes.dex */
class CryptoException extends Exception {
    private PluginError error;

    CryptoException(String str, Exception exc) {
        this(PluginError.BIOMETRIC_UNKNOWN_ERROR, str, exc);
    }

    CryptoException(PluginError pluginError) {
        this(pluginError, pluginError.getMessage(), null);
    }

    CryptoException(PluginError pluginError, Exception exc) {
        this(pluginError, pluginError.getMessage(), exc);
    }

    private CryptoException(PluginError pluginError, String str, Exception exc) {
        super(str, exc);
        this.error = pluginError;
    }

    public PluginError getError() {
        return this.error;
    }
}
