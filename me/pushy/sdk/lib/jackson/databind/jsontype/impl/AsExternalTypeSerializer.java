package me.pushy.sdk.lib.jackson.databind.jsontype.impl;

import java.io.IOException;
import me.pushy.sdk.lib.jackson.annotation.JsonTypeInfo;
import me.pushy.sdk.lib.jackson.core.JsonGenerator;
import me.pushy.sdk.lib.jackson.databind.BeanProperty;
import me.pushy.sdk.lib.jackson.databind.jsontype.TypeIdResolver;

/* JADX INFO: loaded from: classes2.dex */
public class AsExternalTypeSerializer extends TypeSerializerBase {
    protected final String _typePropertyName;

    protected final void _writeScalarPrefix(Object obj, JsonGenerator jsonGenerator) throws IOException {
    }

    public AsExternalTypeSerializer(TypeIdResolver typeIdResolver, BeanProperty beanProperty, String str) {
        super(typeIdResolver, beanProperty);
        this._typePropertyName = str;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public AsExternalTypeSerializer forProperty(BeanProperty beanProperty) {
        return this._property == beanProperty ? this : new AsExternalTypeSerializer(this._idResolver, beanProperty, this._typePropertyName);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.TypeSerializerBase, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public String getPropertyName() {
        return this._typePropertyName;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.TypeSerializerBase, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public JsonTypeInfo.As getTypeInclusion() {
        return JsonTypeInfo.As.EXTERNAL_PROPERTY;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForObject(Object obj, JsonGenerator jsonGenerator) throws IOException {
        _writeObjectPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForObject(Object obj, JsonGenerator jsonGenerator, Class<?> cls) throws IOException {
        _writeObjectPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForArray(Object obj, JsonGenerator jsonGenerator) throws IOException {
        _writeArrayPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForArray(Object obj, JsonGenerator jsonGenerator, Class<?> cls) throws IOException {
        _writeArrayPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForScalar(Object obj, JsonGenerator jsonGenerator) throws IOException {
        _writeScalarPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForScalar(Object obj, JsonGenerator jsonGenerator, Class<?> cls) throws IOException {
        _writeScalarPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypeSuffixForObject(Object obj, JsonGenerator jsonGenerator) throws IOException {
        _writeObjectSuffix(obj, jsonGenerator, idFromValue(obj));
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypeSuffixForArray(Object obj, JsonGenerator jsonGenerator) throws IOException {
        _writeArraySuffix(obj, jsonGenerator, idFromValue(obj));
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypeSuffixForScalar(Object obj, JsonGenerator jsonGenerator) throws IOException {
        _writeScalarSuffix(obj, jsonGenerator, idFromValue(obj));
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypePrefixForScalar(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        _writeScalarPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypePrefixForObject(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        _writeObjectPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypePrefixForArray(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        _writeArrayPrefix(obj, jsonGenerator);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypeSuffixForScalar(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        _writeScalarSuffix(obj, jsonGenerator, str);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypeSuffixForObject(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        _writeObjectSuffix(obj, jsonGenerator, str);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypeSuffixForArray(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        _writeArraySuffix(obj, jsonGenerator, str);
    }

    protected final void _writeObjectPrefix(Object obj, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeStartObject();
    }

    protected final void _writeArrayPrefix(Object obj, JsonGenerator jsonGenerator) throws IOException {
        jsonGenerator.writeStartArray();
    }

    protected final void _writeScalarSuffix(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (str != null) {
            jsonGenerator.writeStringField(this._typePropertyName, str);
        }
    }

    protected final void _writeObjectSuffix(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        jsonGenerator.writeEndObject();
        if (str != null) {
            jsonGenerator.writeStringField(this._typePropertyName, str);
        }
    }

    protected final void _writeArraySuffix(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        jsonGenerator.writeEndArray();
        if (str != null) {
            jsonGenerator.writeStringField(this._typePropertyName, str);
        }
    }
}
