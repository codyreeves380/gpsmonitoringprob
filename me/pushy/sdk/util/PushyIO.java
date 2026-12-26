package me.pushy.sdk.util;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

/* JADX INFO: loaded from: classes2.dex */
public class PushyIO {
    public static String readFromFile(String str, Context context) throws Exception {
        BufferedReader bufferedReader = new BufferedReader(new FileReader(new File(str)));
        String line = bufferedReader.readLine();
        bufferedReader.close();
        return line;
    }

    public static boolean fileExists(String str) {
        return new File(str).exists();
    }
}
