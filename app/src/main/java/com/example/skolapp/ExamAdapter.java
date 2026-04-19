package com.example.skolapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ViewHolder> {

    public interface OnStartClickListener {
        void onStartClick(ExamModel exam);
    }

    private final ArrayList<ExamModel> exams;
    private final OnStartClickListener listener;

    public ExamAdapter(ArrayList<ExamModel> exams, OnStartClickListener listener) {
        this.exams    = exams;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exam, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExamModel exam = exams.get(position);

        holder.tvTitle.setText(exam.getTitle());
        holder.tvSubject.setText(exam.getSubject());
        holder.tvQuestions.setText(exam.getTotalQuestions() + " questions");
        holder.tvDuration.setText(exam.getDurationMinutes() + " mins");

        holder.btnStart.setOnClickListener(v -> {
            if (listener != null) listener.onStartClick(exam);
        });
    }

    @Override
    public int getItemCount() {
        return exams.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvQuestions, tvDuration;
        Button   btnStart;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle     = itemView.findViewById(R.id.tvExamTitle);
            tvSubject   = itemView.findViewById(R.id.tvExamSubject);
            tvQuestions = itemView.findViewById(R.id.tvQuestionCount);
            tvDuration  = itemView.findViewById(R.id.tvDuration);
            btnStart    = itemView.findViewById(R.id.btnStartExam);
        }
    }
}