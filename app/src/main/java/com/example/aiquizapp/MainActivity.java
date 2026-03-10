package com.example.aiquizapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aiquizapp.util.PreferenceManager;
import com.example.aiquizapp.viewmodel.QuizViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private QuizViewModel viewModel;
    private PreferenceManager preferenceManager;

    private TextView tvTotalQuizzes;
    private TextView tvAvgScore;
    private TextView tvBestScore;
    private TextView tvGreeting;
    private TextView tvEmptyRecent;
    private TextView tvProfileInitials;

    private QuizHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        preferenceManager = new PreferenceManager(this);
        syncUserNameFromFirebase();

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        bindViews();
        setupClickListeners();
        setupRecyclerView();
        setupBottomNavigation();
        observeData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncUserNameFromFirebase();
        refreshHeaderIdentity();
    }

    private void bindViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        tvTotalQuizzes = findViewById(R.id.tvTotalQuizzes);
        tvAvgScore = findViewById(R.id.tvAvgScore);
        tvBestScore = findViewById(R.id.tvBestScore);
        tvEmptyRecent = findViewById(R.id.tvEmptyRecent);
        tvProfileInitials = findViewById(R.id.tvProfileInitials);

        refreshHeaderIdentity();
    }

    private void refreshHeaderIdentity() {
        String name = preferenceManager.getUserName();
        if (tvGreeting != null) {
            tvGreeting.setText("Hello " + name);
        }
        if (tvProfileInitials != null) {
            tvProfileInitials.setText(getInitials(name));
        }
    }

    private void syncUserNameFromFirebase() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String candidate = user.getDisplayName();
        if (TextUtils.isEmpty(candidate)) {
            String email = user.getEmail();
            if (!TextUtils.isEmpty(email) && email.contains("@")) {
                candidate = email.substring(0, email.indexOf('@'));
            }
        }

        if (TextUtils.isEmpty(candidate)) return;

        String normalized = candidate.trim();
        if (normalized.isEmpty()) return;

        normalized = Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
        if (!normalized.equals(preferenceManager.getUserName())) {
            preferenceManager.setUserName(normalized);
        }
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "U";

        String[] words = name.trim().split("\\s+");
        if (words.length == 1 && words[0].length() > 0) {
            return String.valueOf(words[0].charAt(0)).toUpperCase();
        }

        if (words.length > 1 && words[0].length() > 0 && words[words.length - 1].length() > 0) {
            return (String.valueOf(words[0].charAt(0))
                    + String.valueOf(words[words.length - 1].charAt(0))).toUpperCase();
        }

        return "U";
    }

    private void setupClickListeners() {
        View btnStartNow = findViewById(R.id.btnStartNow);
        if (btnStartNow != null) {
            btnStartNow.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, CreateQuizActivity.class))
            );
        }

        if (tvProfileInitials != null) {
            tvProfileInitials.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, SettingsActivity.class))
            );
        }
    }

    private void setupRecyclerView() {
        RecyclerView rvRecentQuizzes = findViewById(R.id.rvRecentQuizzes);
        adapter = new QuizHistoryAdapter(item -> {
            Intent intent = new Intent(MainActivity.this, ReviewQuizActivity.class);
            intent.putExtra(ReviewQuizActivity.EXTRA_QUIZ_ID, item.quizId);
            startActivity(intent);
        });
        rvRecentQuizzes.setLayoutManager(new LinearLayoutManager(this));
        rvRecentQuizzes.setAdapter(adapter);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav == null) return;

        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_stats) {
                startActivity(new Intent(this, StatsActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }

            return false;
        });
    }

    private void observeData() {
        viewModel.getTotalQuizCount().observe(this, count -> {
            if (tvTotalQuizzes != null && count != null) {
                tvTotalQuizzes.setText(String.valueOf(count));
            }
        });

        viewModel.getAverageScore().observe(this, avg -> {
            if (tvAvgScore != null) {
                if (avg != null && !avg.isNaN()) {
                    tvAvgScore.setText(String.format("%.0f%%", avg));
                } else {
                    tvAvgScore.setText("--");
                }
            }
        });

        viewModel.getBestScore().observe(this, best -> {
            if (tvBestScore != null) {
                if (best != null && !best.isNaN()) {
                    tvBestScore.setText(String.format("%.0f%%", best));
                } else {
                    tvBestScore.setText("--");
                }
            }
        });

        viewModel.getRecentHistory().observe(this, items -> {
            if (adapter != null && items != null) {
                adapter.submitList(items);

                if (items.isEmpty() && tvEmptyRecent != null) {
                    tvEmptyRecent.setVisibility(View.VISIBLE);
                } else if (tvEmptyRecent != null) {
                    tvEmptyRecent.setVisibility(View.GONE);
                }
            }
        });
    }
}
