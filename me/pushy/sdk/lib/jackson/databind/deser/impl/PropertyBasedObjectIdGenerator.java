package me.pushy.sdk.lib.jackson.databind.deser.impl;

import me.pushy.sdk.lib.jackson.annotation.ObjectIdGenerator;
import me.pushy.sdk.lib.jackson.annotation.ObjectIdGenerators;

/* JADX INFO: loaded from: classes2.dex */
public class PropertyBasedObjectIdGenerator extends ObjectIdGenerators.PropertyGenerator {
    private static final long serialVersionUID = 1;

    @Override // me.pushy.sdk.lib.jackson.annotation.ObjectIdGenerator
    public ObjectIdGenerator<Object> newForSerialization(Object obj) {
        return this;
    }

    public PropertyBasedObjectIdGenerator(Class<?> cls) {
        super(cls);
    }

    @Override // me.pushy.sdk.lib.jackson.annotation.ObjectIdGenerators.Base, me.pushy.sdk.lib.jackson.annotation.ObjectIdGenerator
    public Object generateId(Object obj) {
        throw new UnsupportedOperationException();
    }

    @Override // me.pushy.sdk.lib.jackson.annotation.ObjectIdGenerator
    public ObjectIdGenerator<Object> forScope(Class<?> cls) {
        return cls == this._scope ? this : new PropertyBasedObjectIdGenerator(cls);
    }

    @Override // me.pushy.sdk.lib.jackson.annotation.ObjectIdGenerator
    public ObjectIdGenerator.IdKey key(Object obj) {
        if (obj == null) {
            return null;
        }
        return new ObjectIdGenerator.IdKey(getClass(), this._scope, obj);
    }
}
