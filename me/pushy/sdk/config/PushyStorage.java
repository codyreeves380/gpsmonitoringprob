package me.pushy.sdk.config;

import android.os.Environment;

/* JADX INFO: loaded from: classes.dex */
public class PushyStorage {
    public static final String EXTERNAL_STORAGE_AUTH_KEY_FILE = "registration.key";
    public static final String EXTERNAL_STORAGE_DIRECTORY = Environment.getExternalStorageDirectory() + "/Android/data/me.pushy.sdk/";
    public static final String EXTERNAL_STORAGE_FILE_ENTERPRISE_PREFIX = "enterprise.";
    public static final String EXTERNAL_STORAGE_TOKEN_FILE = "registration.id";
}
