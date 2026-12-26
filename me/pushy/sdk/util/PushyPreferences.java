package me.pushy.sdk.util;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class PushyPreferences {
    public static String getString(String str, String str2, Context context) {
        return PushySingleton.getSettings(context).getString(str, str2);
    }

    public static boolean getBoolean(String str, boolean z, Context context) {
        return PushySingleton.getSettings(context).getBoolean(str, z);
    }

    public static int getInt(String str, int i, Context context) {
        return PushySingleton.getSettings(context).getInt(str, i);
    }

    public static long getLong(String str, long j, Context context) {
        return PushySingleton.getSettings(context).getLong(str, j);
    }

    public static void saveString(String str, String str2, Context context) {
        PushySingleton.getSettings(context).edit().putString(str, str2).commit();
    }

    public static void remove(String str, Context context) {
        PushySingleton.getSettings(context).edit().remove(str).commit();
    }

    public static void saveInt(String str, int i, Context context) {
        PushySingleton.getSettings(context).edit().putInt(str, i).commit();
    }

    public static void saveLong(String str, long j, Context context) {
        PushySingleton.getSettings(context).edit().putLong(str, j).commit();
    }

    public static void saveBoolean(String str, boolean z, Context context) {
        PushySingleton.getSettings(context).edit().putBoolean(str, z).commit();
    }
}
