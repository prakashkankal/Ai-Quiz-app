package com.example.aiquizapp;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import com.google.firebase.auth.FirebaseAuth;

import com.example.aiquizapp.data.database.QuizDatabase;
import com.example.aiquizapp.util.PreferenceManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Settings screen — manages user profile, API key,
 * default quiz settings, and data management.
 */
public class SettingsActivity extends AppCompatActivity {

    private PreferenceManager preferenceManager;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    // Views
    private TextView tvCurrentName;
    private TextView tvDefaultCount, tvDefaultDifficulty;
    private SwitchCompat switchDarkMode;
    private TextView btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferenceManager = new PreferenceManager(this);

        bindViews();
        loadCurrentSettings();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void bindViews() {
        tvCurrentName = findViewById(R.id.tvCurrentName);
        tvDefaultCount = findViewById(R.id.tvDefaultCount);
        tvDefaultDifficulty = findViewById(R.id.tvDefaultDifficulty);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadCurrentSettings() {
        // User name
        tvCurrentName.setText(preferenceManager.getUserName());

        // Default question count
        tvDefaultCount.setText(preferenceManager.getDefaultQuestionCount() + " questions");

        // Default difficulty
        tvDefaultDifficulty.setText(preferenceManager.getDefaultDifficulty());

        // Dark mode switch
        switchDarkMode.setChecked(preferenceManager.isDarkMode());
    }

    private void setupClickListeners() {
        // Back
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // User name
        findViewById(R.id.settingUserName).setOnClickListener(v -> showEditNameDialog());

        // Default question count
        findViewById(R.id.settingDefaultCount).setOnClickListener(v -> showCountPicker());

        // Default difficulty
        findViewById(R.id.settingDefaultDifficulty).setOnClickListener(v -> showDifficultyPicker());

        // Clear all data
        findViewById(R.id.settingClearData).setOnClickListener(v -> showClearDataConfirmation());

        // Dark mode
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setDarkMode(isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // Logout
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav == null) return;

        // Set Settings as selected
        bottomNav.setSelectedItemId(R.id.nav_settings);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(this, StatsActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                // Already here
                return true;
            }
            return false;
        });
    }

    // ──────────────────────────────────────
    // Dialogs
    // ──────────────────────────────────────

    private void showEditNameDialog() {
        EditText input = new EditText(this);
        input.setText(preferenceManager.getUserName());
        input.setPadding(48, 32, 48, 32);
        input.setSingleLine(true);
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
            .setTitle("Display Name")
            .setMessage("This name appears on the dashboard greeting.")
            .setView(input)
            .setPositiveButton("Save", (dialog, which) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty()) {
                    preferenceManager.setUserName(name);
                    tvCurrentName.setText(name);
                    Toast.makeText(this, "Name updated", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showCountPicker() {
        final int[] counts = {5, 10, 15, 20};
        String[] options = {"5 questions", "10 questions", "15 questions", "20 questions"};

        int currentCount = preferenceManager.getDefaultQuestionCount();
        int checkedItem = 1;
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] == currentCount) checkedItem = i;
        }

        new AlertDialog.Builder(this)
            .setTitle("Default Question Count")
            .setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
                preferenceManager.setDefaultQuestionCount(counts[which]);
                tvDefaultCount.setText(counts[which] + " questions");
                dialog.dismiss();
            })
            .show();
    }

    private void showDifficultyPicker() {
        final String[] difficulties = {"Easy", "Medium", "Hard", "Expert"};

        String current = preferenceManager.getDefaultDifficulty();
        int checkedItem = 0;
        for (int i = 0; i < difficulties.length; i++) {
            if (difficulties[i].equals(current)) checkedItem = i;
        }

        new AlertDialog.Builder(this)
            .setTitle("Default Difficulty")
            .setSingleChoiceItems(difficulties, checkedItem, (dialog, which) -> {
                preferenceManager.setDefaultDifficulty(difficulties[which]);
                tvDefaultDifficulty.setText(difficulties[which]);
                dialog.dismiss();
            })
            .show();
    }

    private void showClearDataConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("⚠️ Clear All Data")
            .setMessage("This will permanently delete all quizzes, results, and reset your settings.\n\nThis action cannot be undone!")
            .setPositiveButton("Delete Everything", (dialog, which) -> {
                executor.execute(() -> {
                    // Clear the database
                    QuizDatabase.getInstance(this).clearAllTables();

                    // Clear preferences
                    preferenceManager.clearAll();

                    runOnUiThread(() -> {
                        loadCurrentSettings();
                        Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show();
                    });
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Log Out", (dialog, which) -> {
                // Sign out of Firebase
                FirebaseAuth.getInstance().signOut();

                executor.execute(() -> {
                    // Clear the database
                    QuizDatabase.getInstance(this).clearAllTables();

                    // Clear preferences
                    preferenceManager.clearAll();

                    runOnUiThread(() -> {
                        // Navigate to LoginActivity and clear back-stack
                        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    });
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
