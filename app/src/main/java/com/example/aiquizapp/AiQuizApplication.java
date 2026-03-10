package com.example.aiquizapp;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.aiquizapp.util.PreferenceManager;

public class AiQuizApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        
        PreferenceManager preferenceManager = new PreferenceManager(this);
        if (preferenceManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
