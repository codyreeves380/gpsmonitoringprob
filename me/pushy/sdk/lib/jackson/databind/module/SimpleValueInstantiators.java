package me.pushy.sdk.lib.jackson.databind.module;

import java.io.Serializable;
import java.util.HashMap;
import me.pushy.sdk.lib.jackson.databind.BeanDescription;
import me.pushy.sdk.lib.jackson.databind.DeserializationConfig;
import me.pushy.sdk.lib.jackson.databind.deser.ValueInstantiator;
import me.pushy.sdk.lib.jackson.databind.deser.ValueInstantiators;
import me.pushy.sdk.lib.jackson.databind.type.ClassKey;

/* JADX INFO: loaded from: classes2.dex */
public class SimpleValueInstantiators extends ValueInstantiators.Base implements Serializable {
    private static final long serialVersionUID = -8929386427526115130L;
    protected HashMap<ClassKey, ValueInstantiator> _classMappings = new HashMap<>();

    public SimpleValueInstantiators addValueInstantiator(Class<?> cls, ValueInstantiator valueInstantiator) {
        this._classMappings.put(new ClassKey(cls), valueInstantiator);
        return this;
    }

    @Override // me.pushy.sdk.lib.jackson.databind.deser.ValueInstantiators.Base, me.pushy.sdk.lib.jackson.databind.deser.ValueInstantiators
    public ValueInstantiator findValueInstantiator(DeserializationConfig deserializationConfig, BeanDescription beanDescription, ValueInstantiator valueInstantiator) {
        ValueInstantiator valueInstantiator2 = this._classMappings.get(new ClassKey(beanDescription.getBeanClass()));
        return valueInstantiator2 == null ? valueInstantiator : valueInstantiator2;
    }
}
