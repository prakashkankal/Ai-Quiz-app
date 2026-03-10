package com.example.aiquizapp.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.aiquizapp.data.dao.QuestionDao;
import com.example.aiquizapp.data.dao.QuizDao;
import com.example.aiquizapp.data.dao.QuizResultDao;
import com.example.aiquizapp.data.database.QuizDatabase;
import com.example.aiquizapp.data.model.Question;
import com.example.aiquizapp.data.model.Quiz;
import com.example.aiquizapp.data.model.QuizResult;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository mediates between the data sources (Room DAOs) and the rest of the app.
 * All database writes are dispatched to a background thread via ExecutorService.
 * LiveData queries auto-run on background threads thanks to Room.
 */
public class QuizRepository {

    private final QuizDao quizDao;
    private final QuestionDao questionDao;
    private final QuizResultDao quizResultDao;

    // Single-thread executor for database writes
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public QuizRepository(Application application) {
        QuizDatabase db = QuizDatabase.getInstance(application);
        quizDao = db.quizDao();
        questionDao = db.questionDao();
        quizResultDao = db.quizResultDao();
    }

    // ──────────────────────────────────────────────
    // QUIZ operations
    // ──────────────────────────────────────────────

    /**
     * Insert a new quiz and return its generated ID via callback.
     */
    public void insertQuiz(Quiz quiz, OnQuizInsertedCallback callback) {
        executor.execute(() -> {
            long id = quizDao.insert(quiz);
            if (callback != null) {
                callback.onQuizInserted(id);
            }
        });
    }

    public void updateQuiz(Quiz quiz) {
        executor.execute(() -> quizDao.update(quiz));
    }

    public void deleteQuiz(Quiz quiz) {
        executor.execute(() -> quizDao.delete(quiz));
    }

    public LiveData<List<Quiz>> getAllQuizzes() {
        return quizDao.getAllQuizzes();
    }

    public LiveData<List<com.example.aiquizapp.data.model.QuizHistoryItem>> getQuizHistoryLimited(int limit) {
        return quizDao.getQuizHistoryLimited(limit);
    }

    public LiveData<List<com.example.aiquizapp.data.model.QuizHistoryItem>> getQuizHistoryAll() {
        return quizDao.getQuizHistoryAll();
    }

    public LiveData<Quiz> getQuizById(long quizId) {
        return quizDao.getQuizById(quizId);
    }

    public LiveData<List<Quiz>> getRecentQuizzes(int limit) {
        return quizDao.getRecentQuizzes(limit);
    }

    public LiveData<Integer> getTotalQuizCount() {
        return quizDao.getTotalQuizCount();
    }

    // ──────────────────────────────────────────────
    // QUESTION operations
    // ──────────────────────────────────────────────

    /**
     * Insert all questions for a quiz in bulk.
     */
    public void insertQuestions(List<Question> questions) {
        executor.execute(() -> questionDao.insertAll(questions));
    }

    public LiveData<List<Question>> getQuestionsForQuiz(long quizId) {
        return questionDao.getQuestionsForQuiz(quizId);
    }

    /**
     * Save the user's answer for a specific question.
     */
    public void saveUserAnswer(long questionId, String answer) {
        executor.execute(() -> questionDao.updateUserAnswer(questionId, answer));
    }

    /**
     * Reset all answers for a quiz (for "Retry" functionality).
     */
    public void resetQuizAnswers(long quizId) {
        executor.execute(() -> questionDao.resetAnswersForQuiz(quizId));
    }

    // ──────────────────────────────────────────────
    // RESULT operations
    // ──────────────────────────────────────────────

    /**
     * Save a quiz result after completing a quiz.
     */
    public void insertResult(QuizResult result) {
        executor.execute(() -> quizResultDao.insert(result));
    }

    /**
     * Save a result and also mark the quiz as completed.
     */
    public void completeQuiz(long quizId, QuizResult result) {
        executor.execute(() -> {
            quizResultDao.insert(result);
            Quiz quiz = quizDao.getQuizByIdSync(quizId);
            if (quiz != null) {
                quiz.setCompleted(true);
                quizDao.update(quiz);
            }
        });
    }

    public LiveData<List<QuizResult>> getAllResults() {
        return quizResultDao.getAllResults();
    }

    public LiveData<QuizResult> getLatestResultForQuiz(long quizId) {
        return quizResultDao.getLatestResultForQuiz(quizId);
    }

    public LiveData<List<QuizResult>> getRecentResults(int limit) {
        return quizResultDao.getRecentResults(limit);
    }

    public LiveData<Double> getAverageScore() {
        return quizResultDao.getAverageScore();
    }

    public LiveData<Double> getBestScore() {
        return quizResultDao.getBestScore();
    }

    public LiveData<Integer> getTotalResultsCount() {
        return quizResultDao.getTotalResultsCount();
    }

    // ──────────────────────────────────────────────
    // Callback interface for quiz insertion
    // ──────────────────────────────────────────────

    /**
     * Callback for when a quiz is inserted, returning the new quiz ID.
     * This lets the caller chain the quiz creation with question insertion.
     */
    public interface OnQuizInsertedCallback {
        void onQuizInserted(long quizId);
    }
}
