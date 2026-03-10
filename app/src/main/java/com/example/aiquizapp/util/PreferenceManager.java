package com.example.aiquizapp.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper class for managing user preferences via SharedPreferences.
 * Stores user settings like display name, default quiz configuration,
 * and app state (e.g., dark mode, first launch).
 */
public class PreferenceManager {

    private static final String PREF_NAME = "ai_quiz_preferences";

    // Keys
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_DEFAULT_QUESTION_COUNT = "default_question_count";
    private static final String KEY_DEFAULT_DIFFICULTY = "default_difficulty";
    private static final String KEY_DEFAULT_MODE = "default_mode";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_FIRST_LAUNCH = "first_launch";
    private static final String KEY_TOTAL_QUIZZES_TAKEN = "total_quizzes_taken";
    private static final String KEY_GEMINI_API_KEY = "[GCP_API_KEY]";

    // Defaults
    private static final String DEFAULT_USER_NAME = "Student";
    private static final int DEFAULT_QUESTION_COUNT = 10;
    private static final String DEFAULT_DIFFICULTY = "Easy";
    private static final String DEFAULT_MODE = "Practice";

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // ──────────────────────────────────────
    // User Info
    // ──────────────────────────────────────

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, DEFAULT_USER_NAME);
    }

    public void setUserName(String name) {
        prefs.edit().putString(KEY_USER_NAME, name).apply();
    }

    // ──────────────────────────────────────
    // Default Quiz Settings
    // ──────────────────────────────────────

    public int getDefaultQuestionCount() {
        return prefs.getInt(KEY_DEFAULT_QUESTION_COUNT, DEFAULT_QUESTION_COUNT);
    }

    public void setDefaultQuestionCount(int count) {
        prefs.edit().putInt(KEY_DEFAULT_QUESTION_COUNT, count).apply();
    }

    public String getDefaultDifficulty() {
        return prefs.getString(KEY_DEFAULT_DIFFICULTY, DEFAULT_DIFFICULTY);
    }

    public void setDefaultDifficulty(String difficulty) {
        prefs.edit().putString(KEY_DEFAULT_DIFFICULTY, difficulty).apply();
    }

    public String getDefaultMode() {
        return prefs.getString(KEY_DEFAULT_MODE, DEFAULT_MODE);
    }

    public void setDefaultMode(String mode) {
        prefs.edit().putString(KEY_DEFAULT_MODE, mode).apply();
    }

    // ──────────────────────────────────────
    // App State
    // ──────────────────────────────────────

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public boolean isFirstLaunch() {
        return prefs.getBoolean(KEY_FIRST_LAUNCH, true);
    }

    public void setFirstLaunch(boolean isFirst) {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, isFirst).apply();
    }

    // ──────────────────────────────────────
    // Statistics (lightweight counters)
    // ──────────────────────────────────────

    public int getTotalQuizzesTaken() {
        return prefs.getInt(KEY_TOTAL_QUIZZES_TAKEN, 0);
    }

    public void incrementTotalQuizzesTaken() {
        int current = getTotalQuizzesTaken();
        prefs.edit().putInt(KEY_TOTAL_QUIZZES_TAKEN, current + 1).apply();
    }

    // ──────────────────────────────────────
    // Gemini API Key
    // ──────────────────────────────────────

    public String getGeminiApiKey() {
        return "AIzaSyCjj4tx8ssrLB0eiICWvVol0rSan9aIn8M";
    }

    public void setGeminiApiKey(String apiKey) {
        // No-op: API key is hardcoded
    }

    public boolean hasGeminiApiKey() {
        return true;
    }

    /**
     * Clear all preferences (e.g., on logout or reset).
     */
    public void clearAll() {
        prefs.edit().clear().apply();
    }
}
