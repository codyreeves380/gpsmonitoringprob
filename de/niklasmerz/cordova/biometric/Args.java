package de.niklasmerz.cordova.biometric;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Args {
    private static final String TAG = "ARGS";
    private JSONObject argsObject;
    private JSONArray jsonArray;

    Args(JSONArray jSONArray) {
        this.jsonArray = jSONArray;
    }

    public Boolean getBoolean(String str, Boolean bool) {
        try {
            if (getArgsObject().has(str)) {
                return Boolean.valueOf(getArgsObject().getBoolean(str));
            }
        } catch (JSONException e) {
            Log.e(TAG, "Can't parse '" + str + "'. Default will be used.", e);
        }
        return bool;
    }

    public String getString(String str, String str2) {
        try {
            if (getArgsObject().optString(str) != null && !getArgsObject().optString(str).isEmpty()) {
                return getArgsObject().getString(str);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Can't parse '" + str + "'. Default will be used.", e);
        }
        return str2;
    }

    private JSONObject getArgsObject() throws JSONException {
        JSONObject jSONObject = this.argsObject;
        if (jSONObject != null) {
            return jSONObject;
        }
        JSONObject jSONObject2 = this.jsonArray.getJSONObject(0);
        this.argsObject = jSONObject2;
        return jSONObject2;
    }
}
