package com.getcapacitor.util;

import android.graphics.Color;
import me.pushy.sdk.lib.paho.MqttTopic;

/* JADX INFO: loaded from: classes.dex */
public class WebColor {
    public static int parseColor(String str) {
        if (str.charAt(0) != '#') {
            str = MqttTopic.MULTI_LEVEL_WILDCARD + str;
        }
        if (str.length() != 7 && str.length() != 9) {
            throw new IllegalArgumentException("The encoded color space is invalid or unknown");
        }
        if (str.length() == 7) {
            return Color.parseColor(str);
        }
        return Color.parseColor(MqttTopic.MULTI_LEVEL_WILDCARD + str.substring(7) + str.substring(1, 7));
    }
}
