package me.pushy.sdk.util;

/* JADX INFO: loaded from: classes2.dex */
public class PushyStringUtils {
    public static boolean stringIsNullOrEmpty(String str) {
        return str == null || str.trim().equals("");
    }

    public static boolean equals(String str, String str2) {
        if (str == null && str2 == null) {
            return true;
        }
        if (str == null) {
            return false;
        }
        return str.equals(str2);
    }
}
