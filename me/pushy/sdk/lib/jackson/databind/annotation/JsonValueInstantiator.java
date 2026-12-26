package me.pushy.sdk.lib.jackson.databind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.pushy.sdk.lib.jackson.annotation.JacksonAnnotation;
import me.pushy.sdk.lib.jackson.databind.deser.ValueInstantiator;

/* JADX INFO: loaded from: classes2.dex */
@Target({ElementType.ANNOTATION_TYPE, ElementType.TYPE})
@JacksonAnnotation
@Retention(RetentionPolicy.RUNTIME)
public @interface JsonValueInstantiator {
    Class<? extends ValueInstantiator> value();
}
