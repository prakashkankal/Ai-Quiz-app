package com.example.aiquizapp.data.model;

import androidx.room.ColumnInfo;

/**
 * A projection class used to fetch combined quiz and result data
 * for the history list.
 */
public class QuizHistoryItem {

    public long quizId;
    public long resultId;

    public String topic;
    public int questionCount;
    public String difficulty;
    public String mode;

    @ColumnInfo(name = "scorePercent")
    public double scorePercent;

    @ColumnInfo(name = "completedAt")
    public long completedAt;

    public String getDetailsString() {
        return questionCount + " Qs • " + difficulty + " • " + mode;
    }
}
