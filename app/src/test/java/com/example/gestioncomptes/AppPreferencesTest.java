package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatDelegate;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AppPreferencesTest {

    @Test
    public void normalizesThemeWithSystemFallback() {
        assertEquals(AppPreferences.THEME_LIGHT, AppPreferences.normaliserTheme("light"));
        assertEquals(AppPreferences.THEME_DARK, AppPreferences.normaliserTheme("dark"));
        assertEquals(AppPreferences.THEME_SYSTEM, AppPreferences.normaliserTheme("system"));
        assertEquals(AppPreferences.THEME_SYSTEM, AppPreferences.normaliserTheme(null));
        assertEquals(AppPreferences.THEME_SYSTEM, AppPreferences.normaliserTheme("unknown"));
    }

    @Test
    public void mapsThemeToAppCompatNightMode() {
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, AppPreferences.modeNuitPourTheme("light"));
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppPreferences.modeNuitPourTheme("dark"));
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppPreferences.modeNuitPourTheme("system"));
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppPreferences.modeNuitPourTheme("invalid"));
    }

    @Test
    public void normalizesLanguageAndLocaleTag() {
        assertEquals(AppPreferences.LANGUAGE_FRENCH, AppPreferences.normaliserLangue("fr"));
        assertEquals(AppPreferences.LANGUAGE_ENGLISH, AppPreferences.normaliserLangue("en"));
        assertEquals(AppPreferences.LANGUAGE_SYSTEM, AppPreferences.normaliserLangue("system"));
        assertEquals(AppPreferences.LANGUAGE_SYSTEM, AppPreferences.normaliserLangue(null));
        assertEquals(AppPreferences.LANGUAGE_SYSTEM, AppPreferences.normaliserLangue("es"));

        assertEquals("fr", AppPreferences.tagLanguePourCode("fr"));
        assertEquals("en", AppPreferences.tagLanguePourCode("en"));
        assertEquals("", AppPreferences.tagLanguePourCode("system"));
        assertEquals("", AppPreferences.tagLanguePourCode(null));
    }
}
