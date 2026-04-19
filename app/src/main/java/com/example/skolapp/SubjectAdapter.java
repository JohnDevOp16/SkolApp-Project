package com.example.skolapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    private final List<Subject> subjects;
    private final OnSubjectClickListener listener;

    public interface OnSubjectClickListener {
        void onSubjectClick(Subject subject);
    }

    public SubjectAdapter(List<Subject> subjects, OnSubjectClickListener listener) {
        this.subjects = subjects;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Subject subject = subjects.get(position);

        holder.tvSubjectIcon.setText(subject.getIcon());
        holder.tvSubjectName.setText(subject.getName());
        holder.tvQuestionCount.setText(subject.getQuestionCount() + " questions");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onSubjectClick(subject);
        });
    }

    @Override
    public int getItemCount() { return subjects.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjectIcon, tvSubjectName, tvQuestionCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubjectIcon    = itemView.findViewById(R.id.tvSubjectIcon);
            tvSubjectName    = itemView.findViewById(R.id.tvSubjectName);
            tvQuestionCount  = itemView.findViewById(R.id.tvQuestionCount);
        }
    }
}