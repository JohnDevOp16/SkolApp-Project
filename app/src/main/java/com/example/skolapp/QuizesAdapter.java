package com.example.skolapp;

import android.app.Activity;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class QuizesAdapter extends RecyclerView.Adapter<QuizesAdapter.ViewHolder> {

    private final Activity context;
    private final List<Quiz> quizList;

    public interface OnScoreUpdateListener {
        void onAnswerSubmitted(boolean wasCorrect);
    }

    private final OnScoreUpdateListener scoreListener;

    public QuizesAdapter(Activity context, List<Quiz> quizList, OnScoreUpdateListener scoreListener) {
        this.context       = context;
        this.quizList      = quizList;
        this.scoreListener = scoreListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.quiz_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Quiz quiz = quizList.get(position);

        holder.tvQuestionNumber.setText("Q" + (position + 1) + ".");
        holder.textViewQuestion.setText(quiz.getQuestion());
        holder.optionA.setText(quiz.getOptionA());
        holder.optionB.setText(quiz.getOptionB());
        holder.optionC.setText(quiz.getOptionC());
        holder.optionD.setText(quiz.getOptionD());

        // Reset state
        holder.optionsGroup.clearCheck();
        setRadioGroupEnabled(holder, true);
        holder.tvResult.setVisibility(View.GONE);
        holder.btnSubmit.setVisibility(View.VISIBLE);
        holder.btnSubmit.setEnabled(true);
        resetOptionColors(holder);

        if (quiz.isSubmitted()) applySubmittedState(holder, quiz);

        holder.btnSubmit.setOnClickListener(v -> {
            int checkedId = holder.optionsGroup.getCheckedRadioButtonId();
            if (checkedId == -1) {
                holder.tvResult.setVisibility(View.VISIBLE);
                holder.tvResult.setBackgroundColor(Color.parseColor("#FF9800"));
                holder.tvResult.setText("⚠ Please select an answer first.");
                return;
            }

            RadioButton selected = holder.itemView.findViewById(checkedId);
            String chosenAnswer  = selected.getText().toString();

            quiz.setSubmitted(true);
            quiz.setUserAnswer(chosenAnswer);
            applySubmittedState(holder, quiz);

            boolean correct = chosenAnswer.equals(quiz.getCorrectAnswer());
            if (scoreListener != null) scoreListener.onAnswerSubmitted(correct);
        });
    }

    private void applySubmittedState(ViewHolder holder, Quiz quiz) {
        String correct = quiz.getCorrectAnswer();
        String chosen  = quiz.getUserAnswer();

        setRadioGroupEnabled(holder, false);
        holder.btnSubmit.setVisibility(View.GONE);

        colorOption(holder.optionA, correct, chosen);
        colorOption(holder.optionB, correct, chosen);
        colorOption(holder.optionC, correct, chosen);
        colorOption(holder.optionD, correct, chosen);

        holder.tvResult.setVisibility(View.VISIBLE);
        if (chosen.equals(correct)) {
            holder.tvResult.setBackgroundColor(Color.parseColor("#388E3C"));
            holder.tvResult.setText("✅ Correct!");
        } else {
            holder.tvResult.setBackgroundColor(Color.parseColor("#C62828"));
            holder.tvResult.setText("❌ Wrong!  Correct answer: " + correct);
        }

        RadioButton[] buttons = {holder.optionA, holder.optionB, holder.optionC, holder.optionD};
        for (RadioButton rb : buttons) {
            if (rb.getText().toString().equals(chosen)) { rb.setChecked(true); break; }
        }
    }

    private void colorOption(RadioButton rb, String correct, String chosen) {
        String text = rb.getText().toString();
        if (text.equals(correct))      rb.setTextColor(Color.parseColor("#388E3C"));
        else if (text.equals(chosen))  rb.setTextColor(Color.parseColor("#C62828"));
        else                           rb.setTextColor(Color.parseColor("#212121"));
    }

    private void resetOptionColors(ViewHolder h) {
        int def = Color.parseColor("#212121");
        h.optionA.setTextColor(def); h.optionB.setTextColor(def);
        h.optionC.setTextColor(def); h.optionD.setTextColor(def);
    }

    private void setRadioGroupEnabled(ViewHolder h, boolean enabled) {
        h.optionA.setEnabled(enabled); h.optionB.setEnabled(enabled);
        h.optionC.setEnabled(enabled); h.optionD.setEnabled(enabled);
    }

    @Override
    public int getItemCount() { return quizList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView       tvQuestionNumber, textViewQuestion, tvResult;
        RadioGroup     optionsGroup;
        RadioButton    optionA, optionB, optionC, optionD;
        MaterialButton btnSubmit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            textViewQuestion = itemView.findViewById(R.id.textViewQuestion);
            optionsGroup     = itemView.findViewById(R.id.optionsGroup);
            optionA          = itemView.findViewById(R.id.optionA);
            optionB          = itemView.findViewById(R.id.optionB);
            optionC          = itemView.findViewById(R.id.optionC);
            optionD          = itemView.findViewById(R.id.optionD);
            btnSubmit        = itemView.findViewById(R.id.btnSubmit);
            tvResult         = itemView.findViewById(R.id.tvResult);
        }
    }
}