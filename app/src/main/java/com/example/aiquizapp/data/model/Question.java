package com.example.aiquizapp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Represents a single quiz question entity in the database.
 * Each question belongs to a Quiz (via quizId foreign key) and has
 * 4 multiple-choice options with one correct answer.
 */
@Entity(
    tableName = "questions",
    foreignKeys = @ForeignKey(
        entity = Quiz.class,
        parentColumns = "id",
        childColumns = "quizId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = @Index(value = "quizId")
)
public class Question {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long quizId;          // FK → Quiz.id
    private int questionNumber;    // 1-based index within the quiz
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption;  // "A", "B", "C", or "D"
    private String userAnswer;     // "A", "B", "C", "D", or null if unanswered
    private String explanation;    // AI-generated explanation (optional)

    // Constructor
    public Question(long quizId, int questionNumber, String questionText,
                    String optionA, String optionB, String optionC, String optionD,
                    String correctOption, String explanation) {
        this.quizId = quizId;
        this.questionNumber = questionNumber;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.explanation = explanation;
        this.userAnswer = null; // unanswered by default
    }

    // Check if the user's answer is correct
    public boolean isCorrect() {
        return correctOption != null && correctOption.equals(userAnswer);
    }

    // Check if question has been answered
    public boolean isAnswered() {
        return userAnswer != null;
    }

    // Getters
    public long getId() { return id; }
    public long getQuizId() { return quizId; }
    public int getQuestionNumber() { return questionNumber; }
    public String getQuestionText() { return questionText; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public String getCorrectOption() { return correctOption; }
    public String getUserAnswer() { return userAnswer; }
    public String getExplanation() { return explanation; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setQuizId(long quizId) { this.quizId = quizId; }
    public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    public void setCorrectOption(String correctOption) { this.correctOption = correctOption; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
