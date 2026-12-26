package me.pushy.sdk.lib.jackson.databind.jsonFormatVisitors;

import java.util.HashMap;
import java.util.Map;
import me.pushy.sdk.lib.jackson.annotation.JsonCreator;
import me.pushy.sdk.lib.jackson.annotation.JsonValue;

/* JADX INFO: loaded from: classes2.dex */
public enum JsonFormatTypes {
    STRING,
    NUMBER,
    INTEGER,
    BOOLEAN,
    OBJECT,
    ARRAY,
    NULL,
    ANY;

    private static final Map<String, JsonFormatTypes> _byLCName = new HashMap();

    static {
        for (JsonFormatTypes jsonFormatTypes : values()) {
            _byLCName.put(jsonFormatTypes.name().toLowerCase(), jsonFormatTypes);
        }
    }

    @JsonValue
    public String value() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static JsonFormatTypes forValue(String str) {
        return _byLCName.get(str);
    }
}
