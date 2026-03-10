package com.example.aiquizapp.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.aiquizapp.data.model.Question;

import java.util.List;

/**
 * Data Access Object for Question entity.
 * Provides methods to manage quiz questions in the database.
 */
@Dao
public interface QuestionDao {

    @Insert
    long insert(Question question);

    @Insert
    List<Long> insertAll(List<Question> questions);

    @Update
    void update(Question question);

    @Delete
    void delete(Question question);

    @Query("SELECT * FROM questions WHERE quizId = :quizId ORDER BY questionNumber ASC")
    LiveData<List<Question>> getQuestionsForQuiz(long quizId);

    @Query("SELECT * FROM questions WHERE quizId = :quizId ORDER BY questionNumber ASC")
    List<Question> getQuestionsForQuizSync(long quizId);

    @Query("SELECT * FROM questions WHERE id = :questionId")
    Question getQuestionById(long questionId);

    @Query("UPDATE questions SET userAnswer = :answer WHERE id = :questionId")
    void updateUserAnswer(long questionId, String answer);

    @Query("SELECT COUNT(*) FROM questions WHERE quizId = :quizId AND userAnswer IS NOT NULL")
    int getAnsweredCount(long quizId);

    @Query("SELECT COUNT(*) FROM questions WHERE quizId = :quizId AND userAnswer = correctOption")
    int getCorrectCount(long quizId);

    @Query("DELETE FROM questions WHERE quizId = :quizId")
    void deleteQuestionsForQuiz(long quizId);

    @Query("UPDATE questions SET userAnswer = NULL WHERE quizId = :quizId")
    void resetAnswersForQuiz(long quizId);
}
