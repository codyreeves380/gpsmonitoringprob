package de.niklasmerz.cordova.biometric;

/* JADX INFO: loaded from: classes.dex */
public enum BiometricActivityType {
    JUST_AUTHENTICATE(1),
    REGISTER_SECRET(2),
    LOAD_SECRET(3);

    private int value;

    BiometricActivityType(int i) {
        this.value = i;
    }

    public int getValue() {
        return this.value;
    }

    public static BiometricActivityType fromValue(int i) {
        for (BiometricActivityType biometricActivityType : values()) {
            if (biometricActivityType.getValue() == i) {
                return biometricActivityType;
            }
        }
        return null;
    }
}
