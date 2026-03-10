package com.example.aiquizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aiquizapp.viewmodel.QuizViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class StatsActivity extends AppCompatActivity {

    private QuizViewModel viewModel;
    private QuizHistoryAdapter adapter;

    private TextView tvTotalQuizzes;
    private TextView tvAvgScore;
    private TextView tvBestScore;
    private TextView tvEmptyHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        viewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        bindViews();
        setupRecyclerView();
        setupBottomNavigation();
        observeData();
    }

    private void bindViews() {
        tvTotalQuizzes = findViewById(R.id.tvStatsTotalQuizzes);
        tvAvgScore = findViewById(R.id.tvStatsAvgScore);
        tvBestScore = findViewById(R.id.tvStatsBestScore);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);

        // Back button functions as "up" navigation to previous screen or dashboard
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        RecyclerView rvHistory = findViewById(R.id.rvHistory);
        adapter = new QuizHistoryAdapter(item -> {
            // Optional: Handle history item click
        });

        // Use a LinearLayoutManager
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(adapter);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav == null) return;

        // Set Stats as selected
        bottomNav.setSelectedItemId(R.id.nav_stats);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_stats) {
                // Already here
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }

    private void observeData() {
        // Total count
        viewModel.getTotalQuizCount().observe(this, count -> {
            if (count != null) {
                tvTotalQuizzes.setText(String.valueOf(count));
            }
        });

        // Average score
        viewModel.getAverageScore().observe(this, avg -> {
            if (avg != null && !avg.isNaN()) {
                tvAvgScore.setText(String.format("%.0f%%", avg));
            } else {
                tvAvgScore.setText("—");
            }
        });

        // Best score
        viewModel.getBestScore().observe(this, best -> {
            if (best != null && !best.isNaN()) {
                tvBestScore.setText(String.format("%.0f%%", best));
            } else {
                tvBestScore.setText("—");
            }
        });

        // History list
        viewModel.getAllHistory().observe(this, items -> {
            if (items != null) {
                adapter.submitList(items);

                if (items.isEmpty()) {
                    tvEmptyHistory.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyHistory.setVisibility(View.GONE);
                }
            }
        });
    }
}
