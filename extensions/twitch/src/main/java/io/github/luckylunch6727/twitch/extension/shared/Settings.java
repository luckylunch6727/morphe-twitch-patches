package io.github.luckylunch6727.twitch.extension.shared;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings of this patch bundle, stored in their own preferences file.
 * Until {@link #init(Context)} is called, every setting returns its default value.
 */
public final class Settings {
    private static final String PREFERENCES_NAME = "morphe_twitch_patches";

    private static volatile SharedPreferences preferences;
    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    // Hide landscape chat.
    public static final BooleanSetting HIDE_LANDSCAPE_CHAT = new BooleanSetting("hide_landscape_chat", true);

    // Danmaku chat.
    public static final BooleanSetting DANMAKU_ENABLED = new BooleanSetting("danmaku_enabled", true);
    public static final BooleanSetting DANMAKU_IN_PORTRAIT = new BooleanSetting("danmaku_in_portrait", false);
    public static final IntSetting DANMAKU_TEXT_SIZE_SP = new IntSetting("danmaku_text_size_sp", 20, 12, 40);
    public static final IntSetting DANMAKU_SPEED_PERCENT = new IntSetting("danmaku_speed_percent", 100, 50, 250);
    public static final IntSetting DANMAKU_OPACITY_PERCENT = new IntSetting("danmaku_opacity_percent", 85, 20, 100);
    /** 0: whole player, 1: top half, 2: top third. */
    public static final IntSetting DANMAKU_AREA = new IntSetting("danmaku_area", 0, 0, 2);
    public static final IntSetting DANMAKU_MAX_COUNT = new IntSetting("danmaku_max_count", 40, 5, 150);

    private Settings() {
    }

    public static void init(Context context) {
        if (preferences != null || context == null) return;
        synchronized (Settings.class) {
            if (preferences == null) {
                preferences = context.getApplicationContext()
                        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
            }
        }
    }

    /** Called on the main thread after a setting is changed from the settings screen. */
    public static void addChangeListener(Runnable listener) {
        LISTENERS.addIfAbsent(listener);
    }

    static void notifyChanged() {
        for (Runnable listener : LISTENERS) {
            try {
                listener.run();
            } catch (Throwable t) {
                Logger.e("Settings listener failed", t);
            }
        }
    }

    public static final class BooleanSetting {
        public final String key;
        public final boolean defaultValue;

        BooleanSetting(String key, boolean defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public boolean get() {
            SharedPreferences p = preferences;
            return p == null ? defaultValue : p.getBoolean(key, defaultValue);
        }

        public void set(boolean value) {
            SharedPreferences p = preferences;
            if (p == null) return;
            p.edit().putBoolean(key, value).apply();
            notifyChanged();
        }
    }

    public static final class IntSetting {
        public final String key;
        public final int defaultValue;
        public final int min;
        public final int max;

        IntSetting(String key, int defaultValue, int min, int max) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
        }

        public int get() {
            SharedPreferences p = preferences;
            int value = p == null ? defaultValue : p.getInt(key, defaultValue);
            return Math.max(min, Math.min(max, value));
        }

        public void set(int value) {
            SharedPreferences p = preferences;
            if (p == null) return;
            p.edit().putInt(key, Math.max(min, Math.min(max, value))).apply();
            notifyChanged();
        }
    }
}
