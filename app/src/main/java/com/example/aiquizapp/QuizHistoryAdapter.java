package com.example.aiquizapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aiquizapp.data.model.QuizHistoryItem;

import java.util.ArrayList;
import java.util.List;

public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.ViewHolder> {

    private List<QuizHistoryItem> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(QuizHistoryItem item);
    }

    public QuizHistoryAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<QuizHistoryItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quiz_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuizHistoryItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTopic;
        private final TextView tvDetails;
        private final TextView tvScore;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTopic = itemView.findViewById(R.id.tvQuizTopic);
            tvDetails = itemView.findViewById(R.id.tvQuizDetails);
            tvScore = itemView.findViewById(R.id.tvQuizScore);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(items.get(position));
                }
            });
        }

        public void bind(QuizHistoryItem item) {
            tvTopic.setText(item.topic);
            tvDetails.setText(item.getDetailsString());
            tvScore.setText(String.format("%.0f%%", item.scorePercent));
        }
    }
}
