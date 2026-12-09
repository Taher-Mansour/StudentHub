package com.example.gestioncomptes;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/**
 * Stores and applies user theme and language preferences using SharedPreferences.
 */
public final class AppPreferences {

    private static final String PREFS_NAME = "studenthub_preferences";
    private static final String KEY_THEME = "pref_theme";
    private static final String KEY_LANGUAGE = "pref_language";

    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";

    public static final String LANGUAGE_SYSTEM = "system";
    public static final String LANGUAGE_FRENCH = "fr";
    public static final String LANGUAGE_ENGLISH = "en";

    private AppPreferences() { }

    public static String normaliserTheme(String theme) {
        if (THEME_LIGHT.equals(theme)) {
            return THEME_LIGHT;
        }
        if (THEME_DARK.equals(theme)) {
            return THEME_DARK;
        }
        return THEME_SYSTEM;
    }

    public static String normaliserLangue(String langue) {
        if (LANGUAGE_FRENCH.equals(langue)) {
            return LANGUAGE_FRENCH;
        }
        if (LANGUAGE_ENGLISH.equals(langue)) {
            return LANGUAGE_ENGLISH;
        }
        return LANGUAGE_SYSTEM;
    }

    public static int modeNuitPourTheme(String theme) {
        String normalise = normaliserTheme(theme);
        if (THEME_LIGHT.equals(normalise)) {
            return AppCompatDelegate.MODE_NIGHT_NO;
        }
        if (THEME_DARK.equals(normalise)) {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }
        return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
    }

    public static String tagLanguePourCode(String langue) {
        String normalise = normaliserLangue(langue);
        if (LANGUAGE_SYSTEM.equals(normalise)) {
            return "";
        }
        return normalise;
    }

    public static String getTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return normaliserTheme(prefs.getString(KEY_THEME, THEME_SYSTEM));
    }

    public static void setTheme(Context context, String theme) {
        String normalise = normaliserTheme(theme);
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME, normalise)
                .apply();
        appliquerTheme(normalise);
    }

    public static String getLangue(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return normaliserLangue(prefs.getString(KEY_LANGUAGE, LANGUAGE_SYSTEM));
    }

    public static void setLangue(Context context, String langue) {
        String normalise = normaliserLangue(langue);
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANGUAGE, normalise)
                .apply();
        appliquerLangue(normalise);
    }

    public static void appliquerTheme(String theme) {
        int targetMode = modeNuitPourTheme(theme);
        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            AppCompatDelegate.setDefaultNightMode(targetMode);
        }
    }

    public static void appliquerLangue(String langue) {
        String tag = tagLanguePourCode(langue);
        LocaleListCompat targetLocales = tag.isEmpty()
                ? LocaleListCompat.getEmptyLocaleList()
                : LocaleListCompat.forLanguageTags(tag);
        if (!targetLocales.equals(AppCompatDelegate.getApplicationLocales())) {
            AppCompatDelegate.setApplicationLocales(targetLocales);
        }
    }

    public static void appliquerPreferences(Context context) {
        appliquerTheme(getTheme(context));
        appliquerLangue(getLangue(context));
    }
}
