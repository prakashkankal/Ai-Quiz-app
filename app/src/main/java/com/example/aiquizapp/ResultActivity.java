package com.example.aiquizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aiquizapp.data.database.QuizDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Displays the results of a completed quiz.
 * Receives score data via Intent extras and displays
 * circular progress, stats cards, and action buttons.
 */
public class ResultActivity extends AppCompatActivity {

    // Intent extra keys
    public static final String EXTRA_QUIZ_ID = "extra_quiz_id";
    public static final String EXTRA_CORRECT = "extra_correct";
    public static final String EXTRA_INCORRECT = "extra_incorrect";
    public static final String EXTRA_TOTAL = "extra_total";
    public static final String EXTRA_SCORE_PERCENT = "extra_score_percent";
    public static final String EXTRA_TIME_TAKEN = "extra_time_taken";
    public static final String EXTRA_TOPIC = "extra_topic";

    // Views
    private ProgressBar resultProgress;
    private TextView tvScorePercent, tvScoreText;
    private TextView tvCorrectCount, tvIncorrectCount;
    private TextView tvAccuracyPercent, tvAccuracyVsAvg;
    private TextView btnRetry, btnDashboard, btnReview;

    // Data
    private long quizId;
    private int correct, incorrect, total;
    private double scorePercent;
    private long timeTaken;
    private String topic;

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Extract data from Intent
        Intent intent = getIntent();
        quizId = intent.getLongExtra(EXTRA_QUIZ_ID, -1);
        correct = intent.getIntExtra(EXTRA_CORRECT, 0);
        incorrect = intent.getIntExtra(EXTRA_INCORRECT, 0);
        total = intent.getIntExtra(EXTRA_TOTAL, 0);
        scorePercent = intent.getDoubleExtra(EXTRA_SCORE_PERCENT, 0);
        timeTaken = intent.getLongExtra(EXTRA_TIME_TAKEN, 0);
        topic = intent.getStringExtra(EXTRA_TOPIC);

        bindViews();
        displayResults();
        setupClickListeners();
    }

    private void bindViews() {
        resultProgress = findViewById(R.id.resultProgress);
        tvScorePercent = findViewById(R.id.tvScorePercent);
        tvScoreText = findViewById(R.id.tvScoreText);
        tvCorrectCount = findViewById(R.id.tvCorrectCount);
        tvIncorrectCount = findViewById(R.id.tvIncorrectCount);
        tvAccuracyPercent = findViewById(R.id.tvAccuracyPercent);
        tvAccuracyVsAvg = findViewById(R.id.tvAccuracyVsAvg);
        btnRetry = findViewById(R.id.btnRetry);
        btnDashboard = findViewById(R.id.btnDashboard);
        btnReview = findViewById(R.id.btnReview);
    }

    private void displayResults() {
        // Circular progress
        int scoreInt = (int) Math.round(scorePercent);
        resultProgress.setProgress(scoreInt);
        tvScorePercent.setText(scoreInt + "%");

        // Score text
        tvScoreText.setText("You scored " + correct + " out of " + total + " points");

        // Stat cards
        if (tvCorrectCount != null) tvCorrectCount.setText(String.valueOf(correct));
        if (tvIncorrectCount != null) tvIncorrectCount.setText(String.valueOf(incorrect));

        // Accuracy
        if (tvAccuracyPercent != null) tvAccuracyPercent.setText(scoreInt + "%");

        // Determine feedback message
        TextView tvFeedback = findViewById(R.id.tvFeedback);
        if (tvFeedback != null) {
            if (scorePercent >= 90) {
                tvFeedback.setText("Excellent! 🎉");
            } else if (scorePercent >= 70) {
                tvFeedback.setText("Great job! 👏");
            } else if (scorePercent >= 50) {
                tvFeedback.setText("Good effort! 💪");
            } else {
                tvFeedback.setText("Keep practicing! 📚");
            }
        }

        // Calculate vs average (compare with DB average)
        executor.execute(() -> {
            try {
                double avgScore = QuizDatabase.getInstance(this).quizResultDao().getAverageScoreSync();
                double diff = scorePercent - avgScore;
                runOnUiThread(() -> {
                    if (tvAccuracyVsAvg != null) {
                        if (diff >= 0) {
                            tvAccuracyVsAvg.setText(String.format("+%.0f%% vs avg", diff));
                            tvAccuracyVsAvg.setTextColor(getResources().getColor(R.color.correct_green, getTheme()));
                        } else {
                            tvAccuracyVsAvg.setText(String.format("%.0f%% vs avg", diff));
                            tvAccuracyVsAvg.setTextColor(getResources().getColor(R.color.incorrect_red, getTheme()));
                        }
                    }
                });
            } catch (Exception e) {
                // First quiz — no average yet
            }
        });
    }

    private void setupClickListeners() {
        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> navigateToDashboard());

        // Retry quiz
        btnRetry.setOnClickListener(v -> {
            executor.execute(() -> {
                // Reset all answers for this quiz
                QuizDatabase.getInstance(this).questionDao().resetAnswersForQuiz(quizId);

                runOnUiThread(() -> {
                    Intent intent = new Intent(ResultActivity.this, QuizActivity.class);
                    intent.putExtra(QuizActivity.EXTRA_QUIZ_ID, quizId);
                    startActivity(intent);
                    finish();
                });
            });
        });

        // Review Answers
        if (btnReview != null) {
            btnReview.setOnClickListener(v -> {
                Intent intent = new Intent(ResultActivity.this, ReviewQuizActivity.class);
                intent.putExtra(ReviewQuizActivity.EXTRA_QUIZ_ID, quizId);
                startActivity(intent);
            });
        }

        // Back to dashboard
        btnDashboard.setOnClickListener(v -> navigateToDashboard());
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(ResultActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        navigateToDashboard();
    }

}
