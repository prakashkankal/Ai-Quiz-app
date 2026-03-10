package com.example.aiquizapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.aiquizapp.data.database.QuizDatabase;
import com.example.aiquizapp.data.model.Question;
import com.example.aiquizapp.data.model.Quiz;
import com.example.aiquizapp.data.model.QuizResult;
import com.example.aiquizapp.util.PreferenceManager;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity for taking a quiz — displays questions one at a time,
 * handles option selection, navigation, timer (Test mode), and
 * calculates the final score.
 */
public class QuizActivity extends AppCompatActivity {

    public static final String EXTRA_QUIZ_ID = "extra_quiz_id";

    // Views
    private TextView tvHeaderTitle, tvTimer, tvQuestionCounter, tvProgressPercent;
    private TextView tvQuestionNumber, tvDifficulty, tvQuestionText;
    private TextView tvOptionAText, tvOptionBText, tvOptionCText, tvOptionDText;
    private TextView tvOptionALabel, tvOptionBLabel, tvOptionCLabel, tvOptionDLabel;
    private ImageView ivOptionAIcon, ivOptionBIcon, ivOptionCIcon, ivOptionDIcon;
    private LinearLayout optionA, optionB, optionC, optionD;
    private LinearLayout timerLayout, explanationCard;
    private TextView tvExplanation;
    private ProgressBar progressBar;
    private TextView btnPrevious, btnNext;
    private ImageView btnBack;

    // Data
    private long quizId;
    private Quiz quiz;
    private List<Question> questions;
    private int currentIndex = 0;
    private String selectedAnswer = null;
    private boolean answered = false; // whether current question has been confirmed
    private boolean isQuizReady = false;

    // Timer
    private CountDownTimer countDownTimer;
    private long timeRemainingMillis;
    private long quizStartTime;

    // Database
    private QuizDatabase database;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        quizId = getIntent().getLongExtra(EXTRA_QUIZ_ID, -1);
        if (quizId == -1) {
            Toast.makeText(this, "Invalid quiz", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        database = QuizDatabase.getInstance(this);
        quizStartTime = System.currentTimeMillis();

        bindViews();
        setupClickListeners();
        setOptionsEnabled(false);
        loadQuizData();
    }

    private void bindViews() {
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvTimer = findViewById(R.id.tvTimer);
        timerLayout = findViewById(R.id.timerLayout);
        tvQuestionCounter = findViewById(R.id.tvQuestionCounter);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        progressBar = findViewById(R.id.progressBar);

        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvQuestionText = findViewById(R.id.tvQuestionText);

        optionA = findViewById(R.id.optionA);
        optionB = findViewById(R.id.optionB);
        optionC = findViewById(R.id.optionC);
        optionD = findViewById(R.id.optionD);

        tvOptionAText = findViewById(R.id.tvOptionAText);
        tvOptionBText = findViewById(R.id.tvOptionBText);
        tvOptionCText = findViewById(R.id.tvOptionCText);
        tvOptionDText = findViewById(R.id.tvOptionDText);

        tvOptionALabel = findViewById(R.id.tvOptionALabel);
        tvOptionBLabel = findViewById(R.id.tvOptionBLabel);
        tvOptionCLabel = findViewById(R.id.tvOptionCLabel);
        tvOptionDLabel = findViewById(R.id.tvOptionDLabel);

        ivOptionAIcon = findViewById(R.id.ivOptionAIcon);
        ivOptionBIcon = findViewById(R.id.ivOptionBIcon);
        ivOptionCIcon = findViewById(R.id.ivOptionCIcon);
        ivOptionDIcon = findViewById(R.id.ivOptionDIcon);

        explanationCard = findViewById(R.id.explanationCard);
        tvExplanation = findViewById(R.id.tvExplanation);

        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupClickListeners() {
        optionA.setOnClickListener(v -> selectOption("A"));
        optionB.setOnClickListener(v -> selectOption("B"));
        optionC.setOnClickListener(v -> selectOption("C"));
        optionD.setOnClickListener(v -> selectOption("D"));

        btnNext.setOnClickListener(v -> onNextClicked());
        btnPrevious.setOnClickListener(v -> onPreviousClicked());
        btnBack.setOnClickListener(v -> onBackPressed());
    }

    private void loadQuizData() {
        executor.execute(() -> {
            quiz = database.quizDao().getQuizByIdSync(quizId);
            questions = database.questionDao().getQuestionsForQuizSync(quizId);

            runOnUiThread(() -> {
                if (quiz == null || questions == null || questions.isEmpty()) {
                    Toast.makeText(this, "No questions found", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                tvHeaderTitle.setText(quiz.getTopic());
                tvDifficulty.setText(quiz.getDifficulty());

                // Start timer if Test mode
                if ("Test".equals(quiz.getMode())) {
                    timerLayout.setVisibility(View.VISIBLE);
                    // 1 minute per question
                    long totalTimeMillis = (long) quiz.getQuestionCount() * 60 * 1000;
                    startTimer(totalTimeMillis);
                }

                isQuizReady = true;
                setOptionsEnabled(true);
                displayQuestion(0);
            });
        });
    }

    // ──────────────────────────────────────
    // Question Display
    // ──────────────────────────────────────

    private void displayQuestion(int index) {
        if (index < 0 || index >= questions.size()) return;

        currentIndex = index;
        Question q = questions.get(index);

        // Update progress
        int total = questions.size();
        int progress = (int) (((index + 1.0) / total) * 100);
        tvQuestionCounter.setText("Question " + (index + 1) + " of " + total);
        tvProgressPercent.setText(progress + "%");
        progressBar.setProgress(progress);

        // Update question card
        tvQuestionNumber.setText("Q" + (index + 1));
        tvQuestionText.setText(q.getQuestionText());

        // Update options
        tvOptionAText.setText(q.getOptionA());
        tvOptionBText.setText(q.getOptionB());
        tvOptionCText.setText(q.getOptionC());
        tvOptionDText.setText(q.getOptionD());

        // Check if question was already answered
        if (q.getUserAnswer() != null) {
            selectedAnswer = q.getUserAnswer();
            answered = true;

            if ("Practice".equals(quiz.getMode())) {
                showAnswerFeedback(q);
            } else {
                // Test mode: just show selection, no feedback
                highlightSelected(selectedAnswer);
            }
        } else {
            selectedAnswer = null;
            answered = false;
            resetOptionStyles();
        }

        // Show/hide explanation card
        if (answered && "Practice".equals(quiz.getMode()) && q.getExplanation() != null
                && !q.getExplanation().isEmpty()) {
            explanationCard.setVisibility(View.VISIBLE);
            tvExplanation.setText(q.getExplanation());
        } else {
            explanationCard.setVisibility(View.GONE);
        }

        // Update navigation buttons
        btnPrevious.setVisibility(index > 0 ? View.VISIBLE : View.INVISIBLE);

        if (index == total - 1) {
            btnNext.setText("Submit");
        } else {
            btnNext.setText("Next");
        }
    }

    // ──────────────────────────────────────
    // Option Selection
    // ──────────────────────────────────────

    private void selectOption(String option) {
        if (!isQuizReady || quiz == null || questions == null
                || currentIndex < 0 || currentIndex >= questions.size()) {
            Toast.makeText(this, "Quiz is still loading. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (answered && "Practice".equals(quiz.getMode())) {
            // In practice mode, once answered, can't change
            return;
        }

        selectedAnswer = option;

        performOptionHapticFeedback();

        if ("Practice".equals(quiz.getMode())) {
            // Immediately confirm and show feedback
            confirmAnswer();
        } else {
            // Test mode: just highlight, allow changing
            highlightSelected(option);
        }
    }

    private void performOptionHapticFeedback() {
        try {
            Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) {
                return;
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
            } else {
                vibrator.vibrate(50);
            }
        } catch (SecurityException ignored) {
            // Haptics are optional; do not crash quiz interaction.
        } catch (RuntimeException ignored) {
            // Defensive guard for device-specific vibration service issues.
        }
    }

    private void confirmAnswer() {
        if (selectedAnswer == null) return;

        Question q = questions.get(currentIndex);
        q.setUserAnswer(selectedAnswer);
        answered = true;

        // Save to database
        executor.execute(() -> database.questionDao().updateUserAnswer(q.getId(), selectedAnswer));

        if ("Practice".equals(quiz.getMode())) {
            showAnswerFeedback(q);

            // Show explanation
            if (q.getExplanation() != null && !q.getExplanation().isEmpty()) {
                explanationCard.setVisibility(View.VISIBLE);
                tvExplanation.setText(q.getExplanation());
            }
        }
    }

    private void highlightSelected(String option) {
        resetOptionStyles();

        LinearLayout selected = getOptionLayout(option);
        if (selected != null) {
            selected.setBackgroundResource(R.drawable.quiz_option_selected);
        }
    }

    private void showAnswerFeedback(Question q) {
        resetOptionStyles();

        String correct = q.getCorrectOption();
        String user = q.getUserAnswer();

        // Highlight correct answer green
        LinearLayout correctLayout = getOptionLayout(correct);
        ImageView correctIcon = getOptionIcon(correct);
        if (correctLayout != null) {
            correctLayout.setBackgroundResource(R.drawable.quiz_option_correct);
        }
        if (correctIcon != null) {
            correctIcon.setVisibility(View.VISIBLE);
            correctIcon.setImageResource(R.drawable.ic_check);
            correctIcon.setColorFilter(getResources().getColor(R.color.correct_green, getTheme()));
        }

        // If user was wrong, highlight their answer red
        if (user != null && !user.equals(correct)) {
            LinearLayout wrongLayout = getOptionLayout(user);
            ImageView wrongIcon = getOptionIcon(user);
            if (wrongLayout != null) {
                wrongLayout.setBackgroundResource(R.drawable.quiz_option_wrong);
            }
            if (wrongIcon != null) {
                wrongIcon.setVisibility(View.VISIBLE);
                wrongIcon.setImageResource(R.drawable.ic_close);
                wrongIcon.setColorFilter(getResources().getColor(R.color.incorrect_red, getTheme()));
            }
        }

        // Disable option clicks
        disableOptions();
    }

    private void resetOptionStyles() {
        optionA.setBackgroundResource(R.drawable.quiz_option_default);
        optionB.setBackgroundResource(R.drawable.quiz_option_default);
        optionC.setBackgroundResource(R.drawable.quiz_option_default);
        optionD.setBackgroundResource(R.drawable.quiz_option_default);

        ivOptionAIcon.setVisibility(View.GONE);
        ivOptionBIcon.setVisibility(View.GONE);
        ivOptionCIcon.setVisibility(View.GONE);
        ivOptionDIcon.setVisibility(View.GONE);

        // Re-enable clicks
        setOptionsEnabled(true);
    }

    private void disableOptions() {
        setOptionsEnabled(false);
    }

    private void setOptionsEnabled(boolean enabled) {
        optionA.setClickable(enabled);
        optionB.setClickable(enabled);
        optionC.setClickable(enabled);
        optionD.setClickable(enabled);
    }

    private LinearLayout getOptionLayout(String option) {
        if (option == null) return null;
        switch (option) {
            case "A": return optionA;
            case "B": return optionB;
            case "C": return optionC;
            case "D": return optionD;
            default: return null;
        }
    }

    private ImageView getOptionIcon(String option) {
        if (option == null) return null;
        switch (option) {
            case "A": return ivOptionAIcon;
            case "B": return ivOptionBIcon;
            case "C": return ivOptionCIcon;
            case "D": return ivOptionDIcon;
            default: return null;
        }
    }

    // ──────────────────────────────────────
    // Navigation
    // ──────────────────────────────────────

    private void onNextClicked() {
        // In Test mode, save the selection before moving
        if ("Test".equals(quiz.getMode()) && selectedAnswer != null && !answered) {
            confirmAnswer();
        }

        if (currentIndex < questions.size() - 1) {
            displayQuestion(currentIndex + 1);
        } else {
            // Last question — submit quiz
            submitQuiz();
        }
    }

    private void onPreviousClicked() {
        if (currentIndex > 0) {
            displayQuestion(currentIndex - 1);
        }
    }

    private void submitQuiz() {
        // Check for unanswered questions in Test mode
        if ("Test".equals(quiz.getMode())) {
            int unanswered = 0;
            for (Question q : questions) {
                if (q.getUserAnswer() == null) unanswered++;
            }

            if (unanswered > 0) {
                new AlertDialog.Builder(this)
                    .setTitle("Unanswered Questions")
                    .setMessage("You have " + unanswered + " unanswered question(s). Submit anyway?")
                    .setPositiveButton("Submit", (d, w) -> calculateAndSaveResult())
                    .setNegativeButton("Review", null)
                    .show();
                return;
            }
        }

        calculateAndSaveResult();
    }

    private void calculateAndSaveResult() {
        // Stop timer
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        final int total = questions.size();
        int correctCount = 0;
        for (Question q : questions) {
            if (q.isCorrect()) correctCount++;
        }
        final int correct = correctCount;
        final int incorrect = total - correct;
        final double scorePercent = (total > 0) ? ((double) correct / total) * 100 : 0;
        final long timeTaken = (System.currentTimeMillis() - quizStartTime) / 1000;

        QuizResult result = new QuizResult(quizId, total, correct, incorrect, scorePercent, timeTaken);

        executor.execute(() -> {
            // Save result
            long resultId = database.quizResultDao().insert(result);

            // Mark quiz as completed
            quiz.setCompleted(true);
            database.quizDao().update(quiz);

            // Increment preference counter
            new PreferenceManager(QuizActivity.this).incrementTotalQuizzesTaken();

            // Navigate to ResultActivity
            runOnUiThread(() -> {
                Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
                intent.putExtra(ResultActivity.EXTRA_QUIZ_ID, quizId);
                intent.putExtra(ResultActivity.EXTRA_CORRECT, correct);
                intent.putExtra(ResultActivity.EXTRA_INCORRECT, incorrect);
                intent.putExtra(ResultActivity.EXTRA_TOTAL, total);
                intent.putExtra(ResultActivity.EXTRA_SCORE_PERCENT, scorePercent);
                intent.putExtra(ResultActivity.EXTRA_TIME_TAKEN, timeTaken);
                intent.putExtra(ResultActivity.EXTRA_TOPIC, quiz.getTopic());
                startActivity(intent);
                finish();
            });
        });
    }

    // ──────────────────────────────────────
    // Timer
    // ──────────────────────────────────────

    private void startTimer(long totalMillis) {
        timeRemainingMillis = totalMillis;

        countDownTimer = new CountDownTimer(totalMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemainingMillis = millisUntilFinished;
                long minutes = millisUntilFinished / 60000;
                long seconds = (millisUntilFinished % 60000) / 1000;
                tvTimer.setText(String.format("%02d:%02d", minutes, seconds));

                // Warning: change color when < 1 minute
                if (millisUntilFinished < 60000) {
                    tvTimer.setTextColor(getResources().getColor(R.color.incorrect_red, getTheme()));
                }
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                Toast.makeText(QuizActivity.this, "Time's up!", Toast.LENGTH_SHORT).show();
                calculateAndSaveResult();
            }
        }.start();
    }

    // ──────────────────────────────────────
    // Back Press
    // ──────────────────────────────────────

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
            .setTitle("Quit Quiz?")
            .setMessage("Your progress will be lost. Are you sure you want to quit?")
            .setPositiveButton("Quit", (d, w) -> {
                if (countDownTimer != null) countDownTimer.cancel();
                super.onBackPressed();
            })
            .setNegativeButton("Continue", null)
            .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
