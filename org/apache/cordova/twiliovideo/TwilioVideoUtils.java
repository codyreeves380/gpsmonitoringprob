package org.apache.cordova.twiliovideo;

import android.util.Log;
import com.twilio.video.TwilioException;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class TwilioVideoUtils {
    private TwilioVideoUtils() {
    }

    public static JSONObject convertToJSON(TwilioException twilioException) {
        JSONObject jSONObject = null;
        try {
            JSONObject jSONObject2 = new JSONObject();
            try {
                jSONObject2.put("code", twilioException.getCode());
                jSONObject2.put("description", twilioException.getLocalizedMessage());
                return jSONObject2;
            } catch (JSONException unused) {
                jSONObject = jSONObject2;
                Log.e(TwilioVideo.TAG, "Error converting Twilio exception to JSON", twilioException);
                return jSONObject;
            }
        } catch (JSONException unused2) {
        }
    }
}
