package com.example.aiquizapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aiquizapp.data.database.QuizDatabase;

public class ReviewQuizActivity extends AppCompatActivity {

    public static final String EXTRA_QUIZ_ID = "extra_quiz_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_quiz);

        long quizId = getIntent().getLongExtra(EXTRA_QUIZ_ID, -1);
        if (quizId == -1) {
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rvReviewQuestions = findViewById(R.id.rvReviewQuestions);
        rvReviewQuestions.setLayoutManager(new LinearLayoutManager(this));
        
        ReviewQuizAdapter adapter = new ReviewQuizAdapter();
        rvReviewQuestions.setAdapter(adapter);

        QuizDatabase.getInstance(this).questionDao().getQuestionsForQuiz(quizId).observe(this, questions -> {
            if (questions != null) {
                adapter.submitList(questions);
            }
        });
    }
}
