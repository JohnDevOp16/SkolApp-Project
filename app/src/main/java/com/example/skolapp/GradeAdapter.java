package com.example.skolapp;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.ViewHolder> {

    public static class SubjectGrade {
        public String subject;
        public double average;
        public int quizCount;

        public SubjectGrade(String subject, double average, int quizCount) {
            this.subject    = subject;
            this.average    = average;
            this.quizCount  = quizCount;
        }

        // Grade letter from average score
        public String getGradeLetter() {
            if (average >= 90) return "A+";
            if (average >= 80) return "A";
            if (average >= 70) return "B";
            if (average >= 60) return "C";
            if (average >= 50) return "D";
            return "F";
        }

        // Color for grade badge
        public int getGradeColor() {
            if (average >= 80) return Color.parseColor("#2E7D32"); // dark green — A
            if (average >= 60) return Color.parseColor("#F57F17"); // amber — C
            if (average >= 50) return Color.parseColor("#E65100"); // orange — D
            return Color.parseColor("#B71C1C");                    // dark red — F
        }
    }

    // Subject → emoji icon map
    private static final Map<String, String> ICONS = new HashMap<String, String>() {{
        put("Chemistry",   "🧪");
        put("Biology",     "🧬");
        put("Physics",     "⚛️");
        put("Mathematics", "📐");
        put("History",     "📜");
        put("Geography",   "🌍");
        put("English",     "📖");
        put("Computer",    "💻");
    }};

    private final List<SubjectGrade> grades;

    public GradeAdapter(List<SubjectGrade> grades) {
        this.grades = grades;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grade_row, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SubjectGrade grade = grades.get(position);

        String icon = ICONS.containsKey(grade.subject) ? ICONS.get(grade.subject) : "📚";
        holder.tvSubjectIcon.setText(icon);
        holder.tvSubjectName.setText(grade.subject);
        holder.tvAvgScore.setText(
                String.format("Avg: %.1f%%  •  Quizzes: %d", grade.average, grade.quizCount));
        holder.tvGradeBadge.setText(grade.getGradeLetter());

        // Set badge color dynamically
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(16f);
        bg.setColor(grade.getGradeColor());
        holder.tvGradeBadge.setBackground(bg);

        // Show divider for all except last item
        holder.divider.setVisibility(
                position < grades.size() - 1 ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() { return grades.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjectIcon, tvSubjectName, tvAvgScore, tvGradeBadge;
        View divider;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubjectIcon  = itemView.findViewById(R.id.tvSubjectIcon);
            tvSubjectName  = itemView.findViewById(R.id.tvSubjectName);
            tvAvgScore     = itemView.findViewById(R.id.tvAvgScore);
            tvGradeBadge   = itemView.findViewById(R.id.tvGradeBadge);
            divider        = itemView.findViewById(R.id.gradeDivider);
        }
    }
}