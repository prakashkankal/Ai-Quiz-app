package com.example.aiquizapp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Stores the result of a completed quiz attempt.
 * Each result is linked to its parent Quiz via quizId.
 */
@Entity(
    tableName = "quiz_results",
    foreignKeys = @ForeignKey(
        entity = Quiz.class,
        parentColumns = "id",
        childColumns = "quizId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = @Index(value = "quizId")
)
public class QuizResult {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long quizId;           // FK → Quiz.id
    private int totalQuestions;
    private int correctAnswers;
    private int incorrectAnswers;
    private double scorePercent;   // 0.0 – 100.0
    private long timeTakenSeconds; // time spent in seconds
    private long completedAt;      // timestamp in millis

    // Constructor
    public QuizResult(long quizId, int totalQuestions, int correctAnswers,
                      int incorrectAnswers, double scorePercent, long timeTakenSeconds) {
        this.quizId = quizId;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.incorrectAnswers = incorrectAnswers;
        this.scorePercent = scorePercent;
        this.timeTakenSeconds = timeTakenSeconds;
        this.completedAt = System.currentTimeMillis();
    }

    // Helper to get a formatted score string like "7/10"
    public String getScoreFraction() {
        return correctAnswers + "/" + totalQuestions;
    }

    // Helper to get formatted time like "2m 30s"
    public String getFormattedTime() {
        long minutes = timeTakenSeconds / 60;
        long seconds = timeTakenSeconds % 60;
        if (minutes > 0) {
            return minutes + "m " + seconds + "s";
        }
        return seconds + "s";
    }

    // Getters
    public long getId() { return id; }
    public long getQuizId() { return quizId; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getCorrectAnswers() { return correctAnswers; }
    public int getIncorrectAnswers() { return incorrectAnswers; }
    public double getScorePercent() { return scorePercent; }
    public long getTimeTakenSeconds() { return timeTakenSeconds; }
    public long getCompletedAt() { return completedAt; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setQuizId(long quizId) { this.quizId = quizId; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }
    public void setIncorrectAnswers(int incorrectAnswers) { this.incorrectAnswers = incorrectAnswers; }
    public void setScorePercent(double scorePercent) { this.scorePercent = scorePercent; }
    public void setTimeTakenSeconds(long timeTakenSeconds) { this.timeTakenSeconds = timeTakenSeconds; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }
}
