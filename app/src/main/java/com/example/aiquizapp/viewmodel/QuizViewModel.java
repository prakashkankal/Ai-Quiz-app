package com.example.aiquizapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.aiquizapp.data.model.Quiz;
import com.example.aiquizapp.data.model.QuizResult;
import com.example.aiquizapp.data.repository.QuizRepository;

import java.util.List;

/**
 * ViewModel for the main dashboard screen (MainActivity).
 * Exposes LiveData for quiz stats, recent quizzes, and results.
 * Survives configuration changes (e.g., screen rotation).
 */
public class QuizViewModel extends AndroidViewModel {

    private final QuizRepository repository;

    // Dashboard stats
    private final LiveData<Integer> totalQuizCount;
    private final LiveData<Double> averageScore;
    private final LiveData<Double> bestScore;

    // Recent quizzes and results
    private final LiveData<List<Quiz>> recentQuizzes;
    private final LiveData<List<QuizResult>> recentResults;
    private final LiveData<List<Quiz>> allQuizzes;

    public QuizViewModel(@NonNull Application application) {
        super(application);
        repository = new QuizRepository(application);

        totalQuizCount = repository.getTotalQuizCount();
        averageScore = repository.getAverageScore();
        bestScore = repository.getBestScore();
        recentQuizzes = repository.getRecentQuizzes(5);
        recentResults = repository.getRecentResults(5);
        allQuizzes = repository.getAllQuizzes();
    }

    // ──────────────────────────────────────
    // Dashboard Stats
    // ──────────────────────────────────────

    public LiveData<Integer> getTotalQuizCount() {
        return totalQuizCount;
    }

    public LiveData<Double> getAverageScore() {
        return averageScore;
    }

    public LiveData<Double> getBestScore() {
        return bestScore;
    }

    // ──────────────────────────────────────
    // Quiz Lists
    // ──────────────────────────────────────

    public LiveData<List<Quiz>> getRecentQuizzes() {
        return recentQuizzes;
    }

    public LiveData<List<Quiz>> getAllQuizzes() {
        return allQuizzes;
    }

    public LiveData<List<QuizResult>> getRecentResults() {
        return recentResults;
    }

    public LiveData<List<com.example.aiquizapp.data.model.QuizHistoryItem>> getRecentHistory() {
        return repository.getQuizHistoryLimited(5);
    }

    public LiveData<List<com.example.aiquizapp.data.model.QuizHistoryItem>> getAllHistory() {
        return repository.getQuizHistoryAll();
    }

    // ──────────────────────────────────────
    // Write Operations
    // ──────────────────────────────────────

    public void deleteQuiz(Quiz quiz) {
        repository.deleteQuiz(quiz);
    }

    public QuizRepository getRepository() {
        return repository;
    }
}
