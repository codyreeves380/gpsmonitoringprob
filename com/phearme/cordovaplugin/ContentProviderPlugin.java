package com.phearme.cordovaplugin;

import android.database.Cursor;
import android.net.Uri;
import com.google.android.gms.actions.SearchIntents;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ContentProviderPlugin extends CordovaPlugin {
    private String WRONG_PARAMS = "Wrong parameters.";
    private String UNKNOWN_ERROR = "Unknown error.";

    @Override // org.apache.cordova.CordovaPlugin
    public boolean execute(String str, JSONArray jSONArray, final CallbackContext callbackContext) throws JSONException {
        if (!str.equals(SearchIntents.EXTRA_QUERY)) {
            return false;
        }
        final JSONObject jSONObject = jSONArray.getJSONObject(0);
        if (jSONObject == null) {
            callbackContext.error(this.WRONG_PARAMS);
            return false;
        }
        this.f5cordova.getThreadPool().execute(new Runnable() { // from class: com.phearme.cordovaplugin.ContentProviderPlugin.1
            @Override // java.lang.Runnable
            public void run() {
                ContentProviderPlugin.this.runQuery(jSONObject, callbackContext);
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runQuery(JSONObject jSONObject, CallbackContext callbackContext) {
        String[] strArr;
        String string;
        String[] strArr2;
        String string2;
        String[] strArr3;
        String[] strArr4;
        try {
            if (!jSONObject.isNull("contentUri")) {
                Uri uri = Uri.parse(jSONObject.getString("contentUri"));
                if (uri == null) {
                    callbackContext.error(this.WRONG_PARAMS);
                    return;
                }
                try {
                    if (jSONObject.isNull("projection")) {
                        strArr4 = null;
                    } else {
                        JSONArray jSONArray = jSONObject.getJSONArray("projection");
                        strArr4 = new String[jSONArray.length()];
                        for (int i = 0; i < jSONArray.length(); i++) {
                            strArr4[i] = jSONArray.getString(i);
                        }
                    }
                    strArr = strArr4;
                } catch (JSONException unused) {
                    strArr = null;
                }
                try {
                    string = !jSONObject.isNull("selection") ? jSONObject.getString("selection") : null;
                } catch (JSONException unused2) {
                    string = null;
                }
                try {
                    if (jSONObject.isNull("selectionArgs")) {
                        strArr3 = null;
                    } else {
                        JSONArray jSONArray2 = jSONObject.getJSONArray("selectionArgs");
                        strArr3 = new String[jSONArray2.length()];
                        for (int i2 = 0; i2 < jSONArray2.length(); i2++) {
                            strArr3[i2] = jSONArray2.getString(i2);
                        }
                    }
                    strArr2 = strArr3;
                } catch (JSONException unused3) {
                    strArr2 = null;
                }
                try {
                    string2 = !jSONObject.isNull("sortOrder") ? jSONObject.getString("sortOrder") : null;
                } catch (JSONException unused4) {
                    string2 = null;
                }
                Cursor cursorQuery = this.f5cordova.getActivity().getContentResolver().query(uri, strArr, string, strArr2, string2);
                JSONArray jSONArray3 = new JSONArray();
                if (cursorQuery == null) {
                    callbackContext.error(this.UNKNOWN_ERROR);
                    return;
                }
                while (cursorQuery != null) {
                    try {
                        if (!cursorQuery.moveToNext()) {
                            break;
                        }
                        JSONObject jSONObject2 = new JSONObject();
                        int columnCount = cursorQuery.getColumnCount();
                        for (int i3 = 0; i3 < columnCount; i3++) {
                            try {
                                jSONObject2.put(cursorQuery.getColumnName(i3), cursorQuery.getString(i3));
                            } catch (JSONException unused5) {
                                jSONObject2 = null;
                            }
                        }
                        jSONArray3.put(jSONObject2);
                    } catch (Throwable th) {
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        throw th;
                    }
                }
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                callbackContext.success(jSONArray3);
                return;
            }
            callbackContext.error(this.WRONG_PARAMS);
        } catch (JSONException unused6) {
            callbackContext.error(this.WRONG_PARAMS);
        }
    }
}
