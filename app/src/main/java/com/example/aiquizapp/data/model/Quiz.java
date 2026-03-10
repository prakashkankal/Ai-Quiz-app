package com.example.aiquizapp.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Represents a quiz entity in the database.
 * Each quiz has a topic, difficulty, mode, and tracks when it was created.
 */
@Entity(tableName = "quizzes")
public class Quiz {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String topic;
    private String difficulty; // "Easy", "Medium", "Hard", "Expert"
    private String mode;       // "Practice", "Test"
    private int questionCount;
    private String resourceType; // "PDF", "Notes", "None"
    private long createdAt;      // timestamp in millis
    private boolean completed;

    // Constructor
    public Quiz(String topic, String difficulty, String mode, int questionCount, String resourceType) {
        this.topic = topic;
        this.difficulty = difficulty;
        this.mode = mode;
        this.questionCount = questionCount;
        this.resourceType = resourceType;
        this.createdAt = System.currentTimeMillis();
        this.completed = false;
    }

    // Getters
    public long getId() { return id; }
    public String getTopic() { return topic; }
    public String getDifficulty() { return difficulty; }
    public String getMode() { return mode; }
    public int getQuestionCount() { return questionCount; }
    public String getResourceType() { return resourceType; }
    public long getCreatedAt() { return createdAt; }
    public boolean isCompleted() { return completed; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setTopic(String topic) { this.topic = topic; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public void setMode(String mode) { this.mode = mode; }
    public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
