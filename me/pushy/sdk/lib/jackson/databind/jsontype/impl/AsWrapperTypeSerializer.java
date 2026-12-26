package me.pushy.sdk.lib.jackson.databind.jsontype.impl;

import java.io.IOException;
import me.pushy.sdk.lib.jackson.annotation.JsonTypeInfo;
import me.pushy.sdk.lib.jackson.core.JsonGenerator;
import me.pushy.sdk.lib.jackson.databind.BeanProperty;
import me.pushy.sdk.lib.jackson.databind.jsontype.TypeIdResolver;
import me.pushy.sdk.lib.jackson.databind.util.ClassUtil;

/* JADX INFO: loaded from: classes2.dex */
public class AsWrapperTypeSerializer extends TypeSerializerBase {
    public AsWrapperTypeSerializer(TypeIdResolver typeIdResolver, BeanProperty beanProperty) {
        super(typeIdResolver, beanProperty);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public AsWrapperTypeSerializer forProperty(BeanProperty beanProperty) {
        return this._property == beanProperty ? this : new AsWrapperTypeSerializer(this._idResolver, beanProperty);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.TypeSerializerBase, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public JsonTypeInfo.As getTypeInclusion() {
        return JsonTypeInfo.As.WRAPPER_OBJECT;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForObject(Object obj, JsonGenerator jsonGenerator) throws IOException {
        String strIdFromValue = idFromValue(obj);
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, strIdFromValue);
            jsonGenerator.writeStartObject();
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeObjectFieldStart(_validTypeId(strIdFromValue));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForObject(Object obj, JsonGenerator jsonGenerator, Class<?> cls) throws IOException {
        String strIdFromValueAndType = idFromValueAndType(obj, cls);
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, strIdFromValueAndType);
            jsonGenerator.writeStartObject();
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeObjectFieldStart(_validTypeId(strIdFromValueAndType));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForArray(Object obj, JsonGenerator jsonGenerator) throws IOException {
        String strIdFromValue = idFromValue(obj);
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, strIdFromValue);
            jsonGenerator.writeStartArray();
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeArrayFieldStart(_validTypeId(strIdFromValue));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForArray(Object obj, JsonGenerator jsonGenerator, Class<?> cls) throws IOException {
        String strIdFromValueAndType = idFromValueAndType(obj, cls);
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, strIdFromValueAndType);
            jsonGenerator.writeStartArray();
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeArrayFieldStart(_validTypeId(strIdFromValueAndType));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForScalar(Object obj, JsonGenerator jsonGenerator) throws IOException {
        String strIdFromValue = idFromValue(obj);
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, strIdFromValue);
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeFieldName(_validTypeId(strIdFromValue));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForScalar(Object obj, JsonGenerator jsonGenerator, Class<?> cls) throws IOException {
        String strIdFromValueAndType = idFromValueAndType(obj, cls);
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, strIdFromValueAndType);
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeFieldName(_validTypeId(strIdFromValueAndType));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypeSuffixForObject(Object obj, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeEndObject();
        if (jsonGenerator.canWriteTypeId()) {
            return;
        }
        jsonGenerator.writeEndObject();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypeSuffixForArray(Object obj, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeEndArray();
        if (jsonGenerator.canWriteTypeId()) {
            return;
        }
        jsonGenerator.writeEndObject();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypeSuffixForScalar(Object obj, JsonGenerator jsonGenerator) throws IOException {
        if (jsonGenerator.canWriteTypeId()) {
            return;
        }
        jsonGenerator.writeEndObject();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypePrefixForObject(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, str);
            jsonGenerator.writeStartObject();
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeObjectFieldStart(_validTypeId(str));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypePrefixForArray(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, str);
            jsonGenerator.writeStartArray();
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeArrayFieldStart(_validTypeId(str));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypePrefixForScalar(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (jsonGenerator.canWriteTypeId()) {
            _writeTypeId(jsonGenerator, str);
        } else {
            jsonGenerator.writeStartObject();
            jsonGenerator.writeFieldName(_validTypeId(str));
        }
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypeSuffixForObject(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (jsonGenerator.canWriteTypeId()) {
            return;
        }
        writeTypeSuffixForObject(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypeSuffixForArray(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (jsonGenerator.canWriteTypeId()) {
            return;
        }
        writeTypeSuffixForArray(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypeSuffixForScalar(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (jsonGenerator.canWriteTypeId()) {
            return;
        }
        writeTypeSuffixForScalar(obj, jsonGenerator);
    }

    protected String _validTypeId(String str) {
        return ClassUtil.nonNullString(str);
    }

    protected final void _writeTypeId(JsonGenerator jsonGenerator, String str) throws IOException {
        if (str != null) {
            jsonGenerator.writeTypeId(str);
        }
    }
}
