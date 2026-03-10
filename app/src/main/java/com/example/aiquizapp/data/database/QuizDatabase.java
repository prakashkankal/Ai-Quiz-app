package com.example.aiquizapp.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.aiquizapp.data.dao.QuestionDao;
import com.example.aiquizapp.data.dao.QuizDao;
import com.example.aiquizapp.data.dao.QuizResultDao;
import com.example.aiquizapp.data.model.Question;
import com.example.aiquizapp.data.model.Quiz;
import com.example.aiquizapp.data.model.QuizResult;

/**
 * Room database for the AI Quiz App.
 * Uses the Singleton pattern so only one instance exists app-wide.
 *
 * Entities: Quiz, Question, QuizResult
 * Version: 1
 */
@Database(
    entities = {Quiz.class, Question.class, QuizResult.class},
    version = 1,
    exportSchema = false
)
public abstract class QuizDatabase extends RoomDatabase {

    private static volatile QuizDatabase INSTANCE;
    private static final String DATABASE_NAME = "ai_quiz_database";

    // Abstract DAO getters
    public abstract QuizDao quizDao();
    public abstract QuestionDao questionDao();
    public abstract QuizResultDao quizResultDao();

    /**
     * Get the singleton database instance.
     * Uses double-checked locking for thread safety.
     */
    public static QuizDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (QuizDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            QuizDatabase.class,
                            DATABASE_NAME
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
