package me.pushy.sdk.lib.jackson.databind.deser.std;

import java.io.IOException;
import me.pushy.sdk.lib.jackson.core.JsonParser;
import me.pushy.sdk.lib.jackson.core.JsonToken;
import me.pushy.sdk.lib.jackson.databind.DeserializationContext;
import me.pushy.sdk.lib.jackson.databind.DeserializationFeature;

/* JADX INFO: loaded from: classes2.dex */
public class StackTraceElementDeserializer extends StdScalarDeserializer<StackTraceElement> {
    private static final long serialVersionUID = 1;

    public StackTraceElementDeserializer() {
        super((Class<?>) StackTraceElement.class);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.JsonDeserializer
    public StackTraceElement deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        JsonToken currentToken = jsonParser.getCurrentToken();
        if (currentToken != JsonToken.START_OBJECT) {
            if (currentToken == JsonToken.START_ARRAY && deserializationContext.isEnabled(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS)) {
                jsonParser.nextToken();
                StackTraceElement stackTraceElementDeserialize = deserialize(jsonParser, deserializationContext);
                if (jsonParser.nextToken() != JsonToken.END_ARRAY) {
                    handleMissingEndArrayForSingle(jsonParser, deserializationContext);
                }
                return stackTraceElementDeserialize;
            }
            return (StackTraceElement) deserializationContext.handleUnexpectedToken(this._valueClass, jsonParser);
        }
        String text = "";
        String text2 = null;
        String text3 = null;
        String text4 = null;
        String text5 = "";
        String text6 = text5;
        int intValue = -1;
        while (true) {
            JsonToken jsonTokenNextValue = jsonParser.nextValue();
            if (jsonTokenNextValue != JsonToken.END_OBJECT) {
                String currentName = jsonParser.getCurrentName();
                if ("className".equals(currentName)) {
                    text = jsonParser.getText();
                } else if ("classLoaderName".equals(currentName)) {
                    text4 = jsonParser.getText();
                } else if ("fileName".equals(currentName)) {
                    text6 = jsonParser.getText();
                } else if ("lineNumber".equals(currentName)) {
                    if (!jsonTokenNextValue.isNumeric()) {
                        return (StackTraceElement) deserializationContext.handleUnexpectedToken(handledType(), jsonTokenNextValue, jsonParser, "Non-numeric token (%s) for property 'lineNumber'", jsonTokenNextValue);
                    }
                    intValue = jsonParser.getIntValue();
                } else if ("methodName".equals(currentName)) {
                    text5 = jsonParser.getText();
                } else if (!"nativeMethod".equals(currentName)) {
                    if ("moduleName".equals(currentName)) {
                        text2 = jsonParser.getText();
                    } else if ("moduleVersion".equals(currentName)) {
                        text3 = jsonParser.getText();
                    } else {
                        handleUnknownProperty(jsonParser, deserializationContext, this._valueClass, currentName);
                    }
                }
            } else {
                return constructValue(deserializationContext, text, text5, text6, intValue, text2, text3, text4);
            }
        }
    }

    @Deprecated
    protected StackTraceElement constructValue(DeserializationContext deserializationContext, String str, String str2, String str3, int i, String str4, String str5) {
        return constructValue(deserializationContext, str, str2, str3, i, str4, str5, null);
    }

    protected StackTraceElement constructValue(DeserializationContext deserializationContext, String str, String str2, String str3, int i, String str4, String str5, String str6) {
        return new StackTraceElement(str, str2, str3, i);
    }
}
