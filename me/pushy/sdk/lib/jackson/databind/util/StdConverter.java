package me.pushy.sdk.lib.jackson.databind.util;

import me.pushy.sdk.lib.jackson.databind.JavaType;
import me.pushy.sdk.lib.jackson.databind.type.TypeFactory;

/* JADX INFO: loaded from: classes2.dex */
public abstract class StdConverter<IN, OUT> implements Converter<IN, OUT> {
    @Override // me.pushy.sdk.lib.jackson.databind.util.Converter
    public abstract OUT convert(IN in);

    @Override // me.pushy.sdk.lib.jackson.databind.util.Converter
    public JavaType getInputType(TypeFactory typeFactory) {
        return _findConverterType(typeFactory).containedType(0);
    }

    @Override // me.pushy.sdk.lib.jackson.databind.util.Converter
    public JavaType getOutputType(TypeFactory typeFactory) {
        return _findConverterType(typeFactory).containedType(1);
    }

    protected JavaType _findConverterType(TypeFactory typeFactory) {
        JavaType javaTypeFindSuperType = typeFactory.constructType(getClass()).findSuperType(Converter.class);
        if (javaTypeFindSuperType != null && javaTypeFindSuperType.containedTypeCount() >= 2) {
            return javaTypeFindSuperType;
        }
        throw new IllegalStateException("Can not find OUT type parameter for Converter of type " + getClass().getName());
    }
}
