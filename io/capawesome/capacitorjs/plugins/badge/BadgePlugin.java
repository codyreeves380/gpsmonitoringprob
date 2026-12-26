package io.capawesome.capacitorjs.plugins.badge;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import me.leolin.shortcutbadger.impl.NewHtcHomeBadger;

/* JADX INFO: loaded from: classes.dex */
@CapacitorPlugin(name = "Badge", permissions = {@Permission(alias = "display", strings = {})})
public class BadgePlugin extends Plugin {
    private Badge implementation;

    @Override // com.getcapacitor.Plugin
    public void load() {
        this.implementation = new Badge(getContext(), getBadgeConfig());
    }

    @Override // com.getcapacitor.Plugin
    public void handleOnResume() {
        super.handleOnResume();
        this.implementation.handleOnResume();
    }

    @PluginMethod
    public void get(PluginCall pluginCall) {
        try {
            int i = this.implementation.get();
            JSObject jSObject = new JSObject();
            jSObject.put(NewHtcHomeBadger.COUNT, i);
            pluginCall.resolve(jSObject);
        } catch (Exception e) {
            pluginCall.reject(e.getLocalizedMessage());
        }
    }

    @PluginMethod
    public void set(PluginCall pluginCall) {
        try {
            this.implementation.set(pluginCall.getInt(NewHtcHomeBadger.COUNT, 0).intValue());
            pluginCall.resolve();
        } catch (Exception e) {
            pluginCall.reject(e.getLocalizedMessage());
        }
    }

    @PluginMethod
    public void increase(PluginCall pluginCall) {
        try {
            this.implementation.increase();
            pluginCall.resolve();
        } catch (Exception e) {
            pluginCall.reject(e.getLocalizedMessage());
        }
    }

    @PluginMethod
    public void decrease(PluginCall pluginCall) {
        try {
            this.implementation.decrease();
            pluginCall.resolve();
        } catch (Exception e) {
            pluginCall.reject(e.getLocalizedMessage());
        }
    }

    @PluginMethod
    public void clear(PluginCall pluginCall) {
        try {
            this.implementation.clear();
            pluginCall.resolve();
        } catch (Exception e) {
            pluginCall.reject(e.getLocalizedMessage());
        }
    }

    @PluginMethod
    public void isSupported(PluginCall pluginCall) {
        try {
            boolean zIsSupported = this.implementation.isSupported();
            JSObject jSObject = new JSObject();
            jSObject.put("isSupported", zIsSupported);
            pluginCall.resolve(jSObject);
        } catch (Exception e) {
            pluginCall.reject(e.getLocalizedMessage());
        }
    }

    private BadgeConfig getBadgeConfig() {
        BadgeConfig badgeConfig = new BadgeConfig();
        badgeConfig.setPersist(Boolean.valueOf(getConfig().getBoolean("persist", badgeConfig.getPersist())).booleanValue());
        badgeConfig.setAutoClear(Boolean.valueOf(getConfig().getBoolean("autoClear", badgeConfig.getAutoClear())).booleanValue());
        return badgeConfig;
    }
}
