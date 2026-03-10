package com.example.aiquizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.net.Uri;
import java.io.InputStream;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import com.example.aiquizapp.api.GeminiApiService;
import com.example.aiquizapp.data.database.QuizDatabase;
import com.example.aiquizapp.data.model.Question;
import com.example.aiquizapp.data.model.Quiz;
import com.example.aiquizapp.util.NetworkUtils;
import com.example.aiquizapp.util.PreferenceManager;
import com.example.aiquizapp.util.SampleQuestionGenerator;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity for creating a new quiz.
 * User selects topic, question count, mode, and difficulty,
 * then generates questions via Gemini AI API (with sample fallback).
 */
public class CreateQuizActivity extends AppCompatActivity {

    // Form state
    private String selectedMode = "Practice";
    private String selectedDifficulty = "Easy";
    private int selectedQuestionCount = 10;
    private String extractedNotes = "";
    private static final int PICK_PDF_REQUEST = 1001;

    // Views
    private EditText etTopic;
    private TextView tvQuestionCount;
    private LinearLayout btnModePractice, btnModeTest;
    private TextView tvPracticeLabel, tvTestLabel;
    private LinearLayout btnUploadPdf;
    private LinearLayout btnPasteNotes;
    private TextView tvResourceError;
    private TextView btnDiffEasy, btnDiffMedium, btnDiffHard, btnDiffExpert;
    private Button btnGenerateQuiz;
    private ImageView btnBack;
    private View loadingOverlay;
    private TextView tvLoadingMessage;
    private ProgressBar pbLoading;

    // Database & Preferences
    private QuizDatabase database;
    private PreferenceManager preferenceManager;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    // Question count options
    private final int[] QUESTION_COUNTS = {5, 10, 15, 20};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_quiz);
        PDFBoxResourceLoader.init(getApplicationContext());

        database = QuizDatabase.getInstance(this);
        preferenceManager = new PreferenceManager(this);

        bindViews();
        setupClickListeners();
        updateModeUI();
        updateDifficultyUI();
    }

    private void bindViews() {
        etTopic = findViewById(R.id.etTopic);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);

        btnModePractice = findViewById(R.id.btnModePractice);
        btnModeTest = findViewById(R.id.btnModeTest);
        tvPracticeLabel = findViewById(R.id.tvPracticeLabel);
        tvTestLabel = findViewById(R.id.tvTestLabel);

        btnUploadPdf = findViewById(R.id.btnUploadPdf);
        btnPasteNotes = findViewById(R.id.btnPasteNotes);
        tvResourceError = findViewById(R.id.tvResourceError);

        btnDiffEasy = findViewById(R.id.btnDiffEasy);
        btnDiffMedium = findViewById(R.id.btnDiffMedium);
        btnDiffHard = findViewById(R.id.btnDiffHard);
        btnDiffExpert = findViewById(R.id.btnDiffExpert);

        btnGenerateQuiz = findViewById(R.id.btnGenerateQuiz);
        btnBack = findViewById(R.id.btnBack);
        loadingOverlay = findViewById(R.id.loadingOverlay);
        tvLoadingMessage = findViewById(R.id.tvLoadingMessage);
        pbLoading = findViewById(R.id.pbLoading);
    }

    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Question count selector
        findViewById(R.id.questionCountSelector).setOnClickListener(v -> showQuestionCountPicker());

        // Mode toggles
        btnModePractice.setOnClickListener(v -> {
            selectedMode = "Practice";
            updateModeUI();
        });
        btnModeTest.setOnClickListener(v -> {
            selectedMode = "Test";
            updateModeUI();
        });

        // Resources
        if (btnUploadPdf != null) {
            btnUploadPdf.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("application/pdf");
                startActivityForResult(intent, PICK_PDF_REQUEST);
            });
        }
        if (btnPasteNotes != null) {
            btnPasteNotes.setOnClickListener(v -> showPasteNotesDialog());
        }

        // Difficulty buttons
        btnDiffEasy.setOnClickListener(v -> { selectedDifficulty = "Easy"; updateDifficultyUI(); });
        btnDiffMedium.setOnClickListener(v -> { selectedDifficulty = "Medium"; updateDifficultyUI(); });
        btnDiffHard.setOnClickListener(v -> { selectedDifficulty = "Hard"; updateDifficultyUI(); });
        btnDiffExpert.setOnClickListener(v -> { selectedDifficulty = "Expert"; updateDifficultyUI(); });

        // Generate quiz
        btnGenerateQuiz.setOnClickListener(v -> generateQuiz());
    }

    // ──────────────────────────────────────
    // UI Updates
    // ──────────────────────────────────────

    private void updateModeUI() {
        if ("Practice".equals(selectedMode)) {
            btnModePractice.setBackgroundResource(R.drawable.banner_bg);
            tvPracticeLabel.setTextColor(getResources().getColor(R.color.white, getTheme()));
            btnModeTest.setBackgroundResource(0);
            tvTestLabel.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
        } else {
            btnModeTest.setBackgroundResource(R.drawable.banner_bg);
            tvTestLabel.setTextColor(getResources().getColor(R.color.white, getTheme()));
            btnModePractice.setBackgroundResource(0);
            tvPracticeLabel.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
        }
    }

    private void updateDifficultyUI() {
        TextView[] buttons = {btnDiffEasy, btnDiffMedium, btnDiffHard, btnDiffExpert};
        for (TextView btn : buttons) {
            btn.setBackgroundResource(R.drawable.edit_text_bg);
            btn.setTextColor(getResources().getColor(R.color.text_primary, getTheme()));
        }

        TextView selected = null;
        switch (selectedDifficulty) {
            case "Easy": selected = btnDiffEasy; break;
            case "Medium": selected = btnDiffMedium; break;
            case "Hard": selected = btnDiffHard; break;
            case "Expert": selected = btnDiffExpert; break;
        }
        if (selected != null) {
            selected.setBackgroundResource(R.drawable.banner_bg);
            selected.setTextColor(getResources().getColor(R.color.white, getTheme()));
        }
    }

    private void showQuestionCountPicker() {
        String[] options = new String[QUESTION_COUNTS.length];
        int checkedItem = 1;

        for (int i = 0; i < QUESTION_COUNTS.length; i++) {
            options[i] = QUESTION_COUNTS[i] + " Questions";
            if (QUESTION_COUNTS[i] == selectedQuestionCount) checkedItem = i;
        }

        new AlertDialog.Builder(this)
            .setTitle("Select Question Count")
            .setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
                selectedQuestionCount = QUESTION_COUNTS[which];
                tvQuestionCount.setText(selectedQuestionCount + " Questions");
                dialog.dismiss();
            })
            .show();
    }
    
    private void showPasteNotesDialog() {
        EditText input = new EditText(this);
        input.setHint("Paste your notes or text here...");
        input.setPadding(48, 32, 48, 32);
        input.setLines(8);
        input.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        if (!extractedNotes.isEmpty()) {
            input.setText(extractedNotes);
        }

        new AlertDialog.Builder(this)
            .setTitle("📄 Paste Notes")
            .setView(input)
            .setPositiveButton("Save", (dialog, which) -> {
                extractedNotes = input.getText().toString().trim();
                if (!extractedNotes.isEmpty()) {
                    updateResourceErrorVisibility();
                    Toast.makeText(this, "Notes saved (" + extractedNotes.length() + " chars)", Toast.LENGTH_SHORT).show();
                }
            })
            .setNeutralButton("Clear", (dialog, which) -> {
                extractedNotes = "";
                updateResourceErrorVisibility();
                Toast.makeText(this, "Notes cleared", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PDF_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                extractTextFromPdf(uri);
            }
        }
    }

    private void extractTextFromPdf(Uri uri) {
        showLoading(true, "Extracting text from PDF...");
        executor.execute(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                PDDocument document = PDDocument.load(is);
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                document.close();
                
                extractedNotes = text.trim();
                
                runOnUiThread(() -> {
                    showLoading(false, null);
                    updateResourceErrorVisibility();
                    Toast.makeText(this, "✅ PDF extracted (" + extractedNotes.length() + " chars)", Toast.LENGTH_SHORT).show();
                    if (etTopic.getText().toString().isEmpty()) {
                        etTopic.setText("PDF Context Quiz");
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    showLoading(false, null);
                    updateResourceErrorVisibility();
                    Toast.makeText(this, "❌ Failed to read PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // ──────────────────────────────────────
    // Quiz Generation
    // ──────────────────────────────────────

    private void generateQuiz() {
        String topic = etTopic.getText().toString().trim();

        if (topic.isEmpty()) {
            etTopic.setError("Please enter a topic");
            etTopic.requestFocus();
            return;
        }

        if (!hasResourceInput()) {
            if (tvResourceError != null) {
                tvResourceError.setVisibility(View.VISIBLE);
            }
            return;
        }
        updateResourceErrorVisibility();

        if (!NetworkUtils.isInternetAvailable(this)) {
            Toast.makeText(this, "No internet connection. Please connect to Wi-Fi or Cellular data to generate an AI quiz.", Toast.LENGTH_LONG).show();
            return;
        }

        // Generate quiz directly utilizing the predefined API key
        generateWithAI(topic);
    }

    private boolean hasResourceInput() {
        return extractedNotes != null && !extractedNotes.trim().isEmpty();
    }

    private void updateResourceErrorVisibility() {
        if (tvResourceError == null) return;
        if (hasResourceInput()) {
            tvResourceError.setVisibility(View.GONE);
        }
    }

    /**
     * Generate quiz with Gemini AI API.
     */
    private void generateWithAI(String topic) {
        showLoading(true, "Generating AI quiz...");

        executor.execute(() -> {
            try {
                // 1. Create Quiz in DB
                Quiz quiz = new Quiz(topic, selectedDifficulty, selectedMode,
                        selectedQuestionCount, "None");
                final long quizId = database.quizDao().insert(quiz);

                // 2. Call Gemini API
                GeminiApiService apiService = new GeminiApiService(
                        preferenceManager.getGeminiApiKey());
                List<Question> questions = apiService.generateQuestions(
                        quizId, topic, selectedDifficulty, selectedQuestionCount, extractedNotes);

                // 3. Validate we got questions
                if (questions == null || questions.isEmpty()) {
                    throw new Exception("No questions were generated");
                }

                // 4. Insert questions into DB
                database.questionDao().insertAll(questions);

                // 5. Navigate to QuizActivity
                runOnUiThread(() -> {
                    showLoading(false, null);
                    updateResourceErrorVisibility();
                    Toast.makeText(this, "✅ Quiz ready! " + questions.size() + " questions generated",
                            Toast.LENGTH_SHORT).show();
                    navigateToQuiz(quizId);
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    showLoading(false, null);
                    updateResourceErrorVisibility();
                    showGenerationFailedDialog(topic, e);
                });
            }
        });
    }

    private void showLoading(boolean isLoading, String message) {
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (pbLoading != null) {
            pbLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (tvLoadingMessage != null) {
            if (isLoading) {
                tvLoadingMessage.setText(message != null ? message : "Generating AI quiz...");
            } else {
                tvLoadingMessage.setText("Generating AI quiz...");
            }
        }

        btnGenerateQuiz.setEnabled(!isLoading);
        btnBack.setEnabled(!isLoading);
        btnGenerateQuiz.setText("Generate Quiz");
    }

    private void showGenerationFailedDialog(String topic, Exception error) {
        String message = buildUserFriendlyErrorMessage(error);

        new AlertDialog.Builder(this)
            .setTitle("AI Generation Failed")
            .setMessage(message + "\n\nWould you like to retry or use sample questions instead?")
            .setPositiveButton("Retry", (d, w) -> generateWithAI(topic))
            .setNeutralButton("Use Sample", (d, w) -> generateWithSampleQuestions())
            .setNegativeButton("Cancel", (d, w) -> btnGenerateQuiz.setEnabled(true))
            .show();
    }

    private String buildUserFriendlyErrorMessage(Exception error) {
        String rawMessage = error != null && error.getMessage() != null
                ? error.getMessage().trim()
                : "";

        if (rawMessage.isEmpty()) {
            return "Could not generate questions because the AI service request failed.";
        }

        String lower = rawMessage.toLowerCase();

        if (rawMessage.contains("503") || lower.contains("unavailable") || lower.contains("overloaded")) {
            return "The AI service is temporarily busy (503). Please try again in a few seconds.";
        }
        if (rawMessage.contains("429") || lower.contains("rate limit")) {
            return "Too many requests were sent to the AI service (429). Please wait a minute and retry.";
        }
        if (rawMessage.contains("401") || rawMessage.contains("403") || lower.contains("authentication")) {
            return "Your Gemini API key appears invalid or blocked. Check it in Settings.";
        }
        if (lower.contains("timeout") || lower.contains("failed to connect")
                || lower.contains("unable to resolve host")) {
            return "Network issue while contacting Gemini. Check your internet connection and retry.";
        }

        if (rawMessage.length() > 220) {
            return rawMessage.substring(0, 220) + "...";
        }
        return rawMessage;
    }

    /**
     * Fallback: generate quiz with local sample questions.
     */
    private void generateWithSampleQuestions() {
        showLoading(true, "Preparing sample quiz...");
        Toast.makeText(this, "Using sample questions...", Toast.LENGTH_SHORT).show();
        final String topic = etTopic.getText().toString().trim();

        executor.execute(() -> {
            try {
                Quiz quiz = new Quiz(topic, selectedDifficulty, selectedMode,
                        selectedQuestionCount, "None");
                final long quizId = database.quizDao().insert(quiz);

                List<Question> questions = SampleQuestionGenerator.generate(
                        quizId, topic, selectedQuestionCount);
                database.questionDao().insertAll(questions);

                runOnUiThread(() -> {
                    showLoading(false, null);
                    updateResourceErrorVisibility();
                    navigateToQuiz(quizId);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    showLoading(false, null);
                    updateResourceErrorVisibility();
                    Toast.makeText(this, "Failed to create sample quiz. Please retry.", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void navigateToQuiz(long quizId) {
        Intent intent = new Intent(CreateQuizActivity.this, QuizActivity.class);
        intent.putExtra(QuizActivity.EXTRA_QUIZ_ID, quizId);
        startActivity(intent);
        finish();
    }

}



