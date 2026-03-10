package com.example.aiquizapp.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.aiquizapp.data.model.Quiz;

import java.util.List;

/**
 * Data Access Object for Quiz entity.
 * Provides methods to perform CRUD operations on the quizzes table.
 */
@Dao
public interface QuizDao {

    @Insert
    long insert(Quiz quiz);

    @Update
    void update(Quiz quiz);

    @Delete
    void delete(Quiz quiz);

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    LiveData<List<Quiz>> getAllQuizzes();

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    List<Quiz> getAllQuizzesSync();

    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    LiveData<Quiz> getQuizById(long quizId);

    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    Quiz getQuizByIdSync(long quizId);

    @Query("SELECT * FROM quizzes WHERE completed = 1 ORDER BY createdAt DESC")
    LiveData<List<Quiz>> getCompletedQuizzes();

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC LIMIT :limit")
    LiveData<List<Quiz>> getRecentQuizzes(int limit);

    @Query("SELECT COUNT(*) FROM quizzes WHERE completed = 1")
    LiveData<Integer> getCompletedQuizCount();

    @Query("SELECT COUNT(*) FROM quizzes")
    LiveData<Integer> getTotalQuizCount();

    @Query("DELETE FROM quizzes WHERE id = :quizId")
    void deleteById(long quizId);

    @Query("SELECT q.id as quizId, r.id as resultId, q.topic, q.questionCount, q.difficulty, q.mode, r.scorePercent, r.completedAt " +
           "FROM quizzes q INNER JOIN quiz_results r ON q.id = r.quizId " +
           "ORDER BY r.completedAt DESC LIMIT :limit")
    LiveData<List<com.example.aiquizapp.data.model.QuizHistoryItem>> getQuizHistoryLimited(int limit);

    @Query("SELECT q.id as quizId, r.id as resultId, q.topic, q.questionCount, q.difficulty, q.mode, r.scorePercent, r.completedAt " +
           "FROM quizzes q INNER JOIN quiz_results r ON q.id = r.quizId " +
           "ORDER BY r.completedAt DESC")
    LiveData<List<com.example.aiquizapp.data.model.QuizHistoryItem>> getQuizHistoryAll();
}
