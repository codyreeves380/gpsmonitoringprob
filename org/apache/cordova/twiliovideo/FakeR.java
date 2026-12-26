package org.apache.cordova.twiliovideo;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class FakeR {
    private Context context;

    public FakeR(Context context) {
        this.context = context;
    }

    public int getId(String str) {
        return getResourceId(this.context, "id", str);
    }

    public int getString(String str) {
        return getResourceId(this.context, "string", str);
    }

    public int getDrawable(String str) {
        return getResourceId(this.context, "drawable", str);
    }

    public int getLayout(String str) {
        return getResourceId(this.context, "layout", str);
    }

    public static int getResourceId(Context context, String str, String str2) {
        return context.getResources().getIdentifier(str2, str, context.getPackageName());
    }
}
