package io.capawesome.capacitorjs.plugins.badge;

import android.content.Context;
import android.content.SharedPreferences;
import com.getcapacitor.Logger;
import me.leolin.shortcutbadger.ShortcutBadger;

/* JADX INFO: loaded from: classes.dex */
public class Badge {
    private static final String STORAGE_KEY = "capacitor.badge";
    private BadgeConfig config;
    private Context context;

    Badge(Context context, BadgeConfig badgeConfig) {
        this.config = badgeConfig;
        if (ShortcutBadger.isBadgeCounterSupported(context)) {
            this.context = context;
        } else {
            this.context = context.getApplicationContext();
        }
        if (this.config.getPersist()) {
            restore();
        }
    }

    public void handleOnResume() {
        try {
            if (this.config.getAutoClear()) {
                set(0);
            }
        } catch (Exception e) {
            Logger.error(e.getLocalizedMessage(), e);
        }
    }

    public int get() {
        return getPrefs().getInt(STORAGE_KEY, 0);
    }

    public void set(int i) {
        SharedPreferences.Editor editorEdit = getPrefs().edit();
        editorEdit.putInt(STORAGE_KEY, i);
        editorEdit.apply();
        ShortcutBadger.applyCount(this.context, i);
    }

    public void increase() {
        set(get() + 1);
    }

    public void decrease() {
        int i = get();
        if (i < 1) {
            return;
        }
        set(i - 1);
    }

    public void clear() {
        set(0);
    }

    public boolean isSupported() {
        int i = get();
        boolean zIsBadgeCounterSupported = ShortcutBadger.isBadgeCounterSupported(this.context);
        if (zIsBadgeCounterSupported) {
            set(i);
        }
        return zIsBadgeCounterSupported;
    }

    private void restore() {
        try {
            ShortcutBadger.applyCount(this.context, get());
        } catch (Exception e) {
            Logger.error(e.getLocalizedMessage(), e);
        }
    }

    private SharedPreferences getPrefs() {
        return this.context.getSharedPreferences(STORAGE_KEY, 0);
    }
}
