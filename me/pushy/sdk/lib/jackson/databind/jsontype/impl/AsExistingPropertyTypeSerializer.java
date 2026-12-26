package me.pushy.sdk.lib.jackson.databind.jsontype.impl;

import java.io.IOException;
import me.pushy.sdk.lib.jackson.annotation.JsonTypeInfo;
import me.pushy.sdk.lib.jackson.core.JsonGenerator;
import me.pushy.sdk.lib.jackson.databind.BeanProperty;
import me.pushy.sdk.lib.jackson.databind.jsontype.TypeIdResolver;

/* JADX INFO: loaded from: classes2.dex */
public class AsExistingPropertyTypeSerializer extends AsPropertyTypeSerializer {
    public AsExistingPropertyTypeSerializer(TypeIdResolver typeIdResolver, BeanProperty beanProperty, String str) {
        super(typeIdResolver, beanProperty, str);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsPropertyTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsArrayTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public AsExistingPropertyTypeSerializer forProperty(BeanProperty beanProperty) {
        return this._property == beanProperty ? this : new AsExistingPropertyTypeSerializer(this._idResolver, beanProperty, this._typePropertyName);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsPropertyTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsArrayTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.impl.TypeSerializerBase, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public JsonTypeInfo.As getTypeInclusion() {
        return JsonTypeInfo.As.EXISTING_PROPERTY;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsPropertyTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsArrayTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForObject(Object obj, JsonGenerator jsonGenerator) throws IOException {
        String strIdFromValue;
        if (jsonGenerator.canWriteTypeId() && (strIdFromValue = idFromValue(obj)) != null) {
            jsonGenerator.writeTypeId(strIdFromValue);
        }
        jsonGenerator.writeStartObject();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsPropertyTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsArrayTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeTypePrefixForObject(Object obj, JsonGenerator jsonGenerator, Class<?> cls) throws IOException {
        String strIdFromValueAndType;
        if (jsonGenerator.canWriteTypeId() && (strIdFromValueAndType = idFromValueAndType(obj, cls)) != null) {
            jsonGenerator.writeTypeId(strIdFromValueAndType);
        }
        jsonGenerator.writeStartObject();
    }

    @Override // me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsPropertyTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.impl.AsArrayTypeSerializer, me.pushy.sdk.lib.jackson.databind.jsontype.TypeSerializer
    public void writeCustomTypePrefixForObject(Object obj, JsonGenerator jsonGenerator, String str) throws IOException {
        if (str != null && jsonGenerator.canWriteTypeId()) {
            jsonGenerator.writeTypeId(str);
        }
        jsonGenerator.writeStartObject();
    }
}
