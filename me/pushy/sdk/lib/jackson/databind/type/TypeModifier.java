package me.pushy.sdk.lib.jackson.databind.type;

import java.lang.reflect.Type;
import me.pushy.sdk.lib.jackson.databind.JavaType;

/* JADX INFO: loaded from: classes2.dex */
public abstract class TypeModifier {
    public abstract JavaType modifyType(JavaType javaType, Type type, TypeBindings typeBindings, TypeFactory typeFactory);
}
