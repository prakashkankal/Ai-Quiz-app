package com.example.aiquizapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aiquizapp.data.model.Question;

import java.util.ArrayList;
import java.util.List;

public class ReviewQuizAdapter extends RecyclerView.Adapter<ReviewQuizAdapter.ViewHolder> {

    private List<Question> questions = new ArrayList<>();

    public void submitList(List<Question> newQuestions) {
        this.questions = newQuestions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review_question, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(questions.get(position), position);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvQuestionNumber;
        private final TextView tvQuestionText;
        private final TextView tvOptionA;
        private final TextView tvOptionB;
        private final TextView tvOptionC;
        private final TextView tvOptionD;
        private final TextView tvUserAnswer;
        private final TextView tvCorrectAnswer;
        private final View explanationContainer;
        private final TextView tvExplanation;

        ViewHolder(View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestionText = itemView.findViewById(R.id.tvQuestionText);
            tvOptionA = itemView.findViewById(R.id.tvOptionA);
            tvOptionB = itemView.findViewById(R.id.tvOptionB);
            tvOptionC = itemView.findViewById(R.id.tvOptionC);
            tvOptionD = itemView.findViewById(R.id.tvOptionD);
            tvUserAnswer = itemView.findViewById(R.id.tvUserAnswer);
            tvCorrectAnswer = itemView.findViewById(R.id.tvCorrectAnswer);
            explanationContainer = itemView.findViewById(R.id.explanationContainer);
            tvExplanation = itemView.findViewById(R.id.tvExplanation);
        }

        void bind(Question q, int position) {
            tvQuestionNumber.setText("Question " + (position + 1));
            tvQuestionText.setText(q.getQuestionText());

            tvOptionA.setText("A. " + q.getOptionA());
            tvOptionB.setText("B. " + q.getOptionB());
            tvOptionC.setText("C. " + q.getOptionC());
            tvOptionD.setText("D. " + q.getOptionD());

            // Reset all styles
            resetOption(tvOptionA);
            resetOption(tvOptionB);
            resetOption(tvOptionC);
            resetOption(tvOptionD);

            String userAns = q.getUserAnswer();
            String correctAns = q.getCorrectOption();

            tvUserAnswer.setText("Your Answer: " + getAnswerText(q, userAns));
            tvCorrectAnswer.setText("Correct Answer: " + getAnswerText(q, correctAns));

            // Highlight Correct Answer
            if (correctAns != null) {
                switch (correctAns) {
                    case "A": tvOptionA.setBackgroundResource(R.drawable.quiz_option_correct); break;
                    case "B": tvOptionB.setBackgroundResource(R.drawable.quiz_option_correct); break;
                    case "C": tvOptionC.setBackgroundResource(R.drawable.quiz_option_correct); break;
                    case "D": tvOptionD.setBackgroundResource(R.drawable.quiz_option_correct); break;
                }
            }

            // Highlight Incorrect User Answer
            if (userAns != null && !userAns.equals(correctAns)) {
                switch (userAns) {
                    case "A": tvOptionA.setBackgroundResource(R.drawable.quiz_option_wrong); break;
                    case "B": tvOptionB.setBackgroundResource(R.drawable.quiz_option_wrong); break;
                    case "C": tvOptionC.setBackgroundResource(R.drawable.quiz_option_wrong); break;
                    case "D": tvOptionD.setBackgroundResource(R.drawable.quiz_option_wrong); break;
                }
            }

            if (q.getExplanation() != null && !q.getExplanation().isEmpty()) {
                explanationContainer.setVisibility(View.VISIBLE);
                tvExplanation.setText(q.getExplanation());
            } else {
                explanationContainer.setVisibility(View.GONE);
            }
        }

        private void resetOption(TextView tv) {
            tv.setBackgroundResource(R.drawable.quiz_option_default);
        }

        private String getAnswerText(Question q, String option) {
            if (option == null) return "Not answered";
            switch (option) {
                case "A":
                    return "A. " + q.getOptionA();
                case "B":
                    return "B. " + q.getOptionB();
                case "C":
                    return "C. " + q.getOptionC();
                case "D":
                    return "D. " + q.getOptionD();
                default:
                    return option;
            }
        }
    }
}
