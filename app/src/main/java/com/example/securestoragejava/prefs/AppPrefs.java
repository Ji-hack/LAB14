package com.example.securestoragejava.prefs;

import android.content.Context;
import android.content.SharedPreferences;

/** Persists basic user settings in a private SharedPreferences file. */
public final class AppPrefs {

    private static final String PREFS_FILE  = "app_user_prefs";
    private static final String KEY_NAME    = "pref_username";
    private static final String KEY_LOCALE  = "pref_locale";
    private static final String KEY_THEME   = "pref_theme";

    private AppPrefs() {}

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
    }

    public static boolean save(Context ctx, String name, String locale, String theme, boolean commit) {
        SharedPreferences.Editor editor = prefs(ctx).edit();
        editor.putString(KEY_NAME,   name.trim());
        editor.putString(KEY_LOCALE, locale);
        editor.putString(KEY_THEME,  theme);
        if (commit) return editor.commit();
        editor.apply();
        return true;
    }

    public static Config load(Context ctx) {
        SharedPreferences sp = prefs(ctx);
        return new Config(
                sp.getString(KEY_NAME,   ""),
                sp.getString(KEY_LOCALE, "fr"),
                sp.getString(KEY_THEME,  "system")
        );
    }

    public static void clear(Context ctx) {
        prefs(ctx).edit().clear().apply();
    }

    /** Immutable snapshot of the persisted configuration. */
    public static final class Config {
        public final String name;
        public final String locale;
        public final String theme;

        Config(String name, String locale, String theme) {
            this.name   = name;
            this.locale = locale;
            this.theme  = theme;
        }
    }
}
