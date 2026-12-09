package com.example.gestioncomptes;

import android.app.Application;

/**
 * Applies saved theme and language preferences at application startup.
 */
public class StudentHubApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppPreferences.appliquerPreferences(this);
    }
}
