package com.example.skolapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MasteryAdapter extends RecyclerView.Adapter<MasteryAdapter.ViewHolder> {

    public static class SubjectStat {
        public String subject;
        public List<Long> scores;
        public double average;
        public long lastScore;

        public SubjectStat(String subject, List<Long> scores) {
            this.subject   = subject;
            this.scores    = scores;
            this.lastScore = scores.isEmpty() ? 0 : scores.get(scores.size() - 1);
            long sum = 0;
            for (long s : scores) sum += s;
            this.average = scores.isEmpty() ? 0 : (double) sum / scores.size();
        }
    }

    private final List<SubjectStat> stats;

    public MasteryAdapter(List<SubjectStat> stats) {
        this.stats = stats;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject_mastery, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SubjectStat stat = stats.get(position);

        holder.tvSubject.setText(stat.subject);
        holder.tvLastScore.setText("Last: " + stat.lastScore + "%");
        holder.tvPercent.setText((int) stat.average + "%");

        // Color code by average
        int arcColor;
        int trackColor = Color.parseColor("#2A2A3E");
        if (stat.average >= 80) {
            arcColor = Color.parseColor("#69F0AE");  // green — excellent
        } else if (stat.average >= 60) {
            arcColor = Color.parseColor("#FFD740");  // yellow — average
        } else {
            arcColor = Color.parseColor("#FF5252");  // red — needs work
        }

        holder.masteryRing.setColors(trackColor, arcColor);
        holder.masteryRing.setStrokeWidth(8f);
        holder.masteryRing.setProgress((float) stat.average, 100f);

        // Sparkline
        if (stat.scores.size() >= 2) {
            holder.sparkline.setScores(stat.scores);
        }
    }

    @Override
    public int getItemCount() { return stats.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CircularProgressView masteryRing;
        SparklineView        sparkline;
        TextView             tvSubject, tvLastScore, tvPercent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            masteryRing  = itemView.findViewById(R.id.masteryRing);
            sparkline    = itemView.findViewById(R.id.sparkline);
            tvSubject    = itemView.findViewById(R.id.tvMasterySubject);
            tvLastScore  = itemView.findViewById(R.id.tvLastScore);
            tvPercent    = itemView.findViewById(R.id.tvMasteryPercent);
        }
    }
}