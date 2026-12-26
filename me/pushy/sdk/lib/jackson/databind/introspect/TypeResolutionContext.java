package me.pushy.sdk.lib.jackson.databind.introspect;

import java.lang.reflect.Type;
import me.pushy.sdk.lib.jackson.databind.JavaType;
import me.pushy.sdk.lib.jackson.databind.type.TypeBindings;
import me.pushy.sdk.lib.jackson.databind.type.TypeFactory;

/* JADX INFO: loaded from: classes2.dex */
public interface TypeResolutionContext {
    JavaType resolveType(Type type);

    public static class Basic implements TypeResolutionContext {
        private final TypeBindings _bindings;
        private final TypeFactory _typeFactory;

        public Basic(TypeFactory typeFactory, TypeBindings typeBindings) {
            this._typeFactory = typeFactory;
            this._bindings = typeBindings;
        }

        @Override // me.pushy.sdk.lib.jackson.databind.introspect.TypeResolutionContext
        public JavaType resolveType(Type type) {
            return this._typeFactory.constructType(type, this._bindings);
        }
    }
}
