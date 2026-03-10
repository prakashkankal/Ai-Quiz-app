package com.example.aiquizapp.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.aiquizapp.data.model.QuizResult;

import java.util.List;

/**
 * Data Access Object for QuizResult entity.
 * Provides methods to store and retrieve quiz results for stats and history.
 */
@Dao
public interface QuizResultDao {

    @Insert
    long insert(QuizResult result);

    @Delete
    void delete(QuizResult result);

    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC")
    LiveData<List<QuizResult>> getAllResults();

    @Query("SELECT * FROM quiz_results WHERE quizId = :quizId ORDER BY completedAt DESC LIMIT 1")
    LiveData<QuizResult> getLatestResultForQuiz(long quizId);

    @Query("SELECT * FROM quiz_results WHERE quizId = :quizId ORDER BY completedAt DESC LIMIT 1")
    QuizResult getLatestResultForQuizSync(long quizId);

    @Query("SELECT * FROM quiz_results ORDER BY completedAt DESC LIMIT :limit")
    LiveData<List<QuizResult>> getRecentResults(int limit);

    @Query("SELECT AVG(scorePercent) FROM quiz_results")
    LiveData<Double> getAverageScore();

    @Query("SELECT MAX(scorePercent) FROM quiz_results")
    LiveData<Double> getBestScore();

    @Query("SELECT COUNT(*) FROM quiz_results")
    LiveData<Integer> getTotalResultsCount();

    @Query("SELECT AVG(scorePercent) FROM quiz_results")
    double getAverageScoreSync();

    @Query("SELECT MAX(scorePercent) FROM quiz_results")
    double getBestScoreSync();
}
