package me.pushy.sdk.lib.jackson.databind.cfg;

/* JADX INFO: loaded from: classes2.dex */
public interface ConfigFeature {
    boolean enabledByDefault();

    boolean enabledIn(int i);

    int getMask();
}
