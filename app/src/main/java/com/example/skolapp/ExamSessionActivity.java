package com.example.skolapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.*;

public class ExamSessionActivity extends AppCompatActivity {

    private TextView tvTimer, tvProgress, tvQuestion;
    private RadioGroup radioGroup;
    private RadioButton optA, optB, optC, optD;
    private Button btnPrev, btnNext, btnSubmit;
    private ProgressBar progressBar;

    private String examId, examTitle;
    private long durationMins;
    private int currentIndex   = 0;
    private int focusLossCount = 0;

    private final List<DataSnapshot> questions = new ArrayList<>();
    private final Map<String, String> answers  = new HashMap<>();

    private CountDownTimer timer;
    private DatabaseReference examsRef, attemptsRef;
    private String userId, attemptKey;
    private boolean examSubmitted = false;
    private boolean examStarted   = false; // ← NEW

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_session);
        enterKioskMode();

        examId       = getIntent().getStringExtra("examId");
        examTitle    = getIntent().getStringExtra("examTitle");
        durationMins = getIntent().getLongExtra("durationMins", 30L);
        if (durationMins <= 0) durationMins = 30L;

        // ── Auth check ────────────────────────────────────────────
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this,
                    "Please log in first.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, Login_activity.class));
            finish();
            return;
        }

        // ── examId check ──────────────────────────────────────────
        if (examId == null || examId.isEmpty()) {
            Toast.makeText(this,
                    "Exam not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        userId     = currentUser.getUid();
        attemptKey = userId + "_" + examId;

        Log.d("EXAM_DEBUG", "userId:     " + userId);
        Log.d("EXAM_DEBUG", "examId:     " + examId);
        Log.d("EXAM_DEBUG", "attemptKey: " + attemptKey);
        Log.d("EXAM_DEBUG", "duration:   " + durationMins + " mins");

        examsRef    = FirebaseDatabase.getInstance()
                .getReference("exams/" + examId + "/questions");
        attemptsRef = FirebaseDatabase.getInstance()
                .getReference("user_attempts/" + attemptKey);

        bindViews();
        createAttempt();
        loadQuestions();
        setupButtons();
    }

    private void bindViews() {
        tvTimer     = findViewById(R.id.tvTimer);
        tvProgress  = findViewById(R.id.tvProgress);
        tvQuestion  = findViewById(R.id.tvQuestion);
        radioGroup  = findViewById(R.id.radioGroup);
        optA        = findViewById(R.id.optA);
        optB        = findViewById(R.id.optB);
        optC        = findViewById(R.id.optC);
        optD        = findViewById(R.id.optD);
        btnPrev     = findViewById(R.id.btnPrev);
        btnNext     = findViewById(R.id.btnNext);
        btnSubmit   = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);

        tvQuestion.setText("Loading questions...");
        tvTimer.setText("--:--");
        tvProgress.setText("Please wait...");
    }

    private void enterKioskMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }


    @Override
    public void onBackPressed() {
        if (!examStarted) {
            finish();
            return;
        }
        Toast.makeText(this,
                "Back disabled during exam.", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (examSubmitted) return;
        if (!examStarted) return; // ← ignore pause before exam loads
        focusLossCount++;
        if (focusLossCount == 1) {
            Toast.makeText(this,
                    "Warning: Do not leave the exam!", Toast.LENGTH_LONG).show();
        } else {
            submitExam(true);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        enterKioskMode();
    }

    private void createAttempt() {
        Map<String, Object> data = new HashMap<>();
        data.put("examId",      examId);
        data.put("userId",      userId);
        data.put("startTime",   ServerValue.TIMESTAMP);
        data.put("isSubmitted", false);
        data.put("isFlagged",   false);
        attemptsRef.setValue(data);
    }

    private void loadQuestions() {
        examsRef.orderByChild("order")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        questions.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            questions.add(ds);
                        }

                        Log.d("EXAM_DEBUG", "Questions loaded: " + questions.size());

                        if (questions.isEmpty()) {
                            tvQuestion.setText(
                                    "No questions found.\n\nCheck Firebase path:\n" +
                                            "exams/" + examId + "/questions");
                            tvTimer.setText("00:00");
                            tvProgress.setText("0 questions loaded");
                            Toast.makeText(ExamSessionActivity.this,
                                    "No questions found in Firebase.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        examStarted = true; // ← exam is live
                        showQuestion(0);
                        startTimer(durationMins * 60 * 1000L);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError e) {
                        tvQuestion.setText("Firebase error: " + e.getMessage());
                        Log.e("EXAM_DEBUG", "Firebase error: " + e.getMessage());
                        Toast.makeText(ExamSessionActivity.this,
                                "Failed to load: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void showQuestion(int idx) {
        DataSnapshot q = questions.get(idx);

        String qText = q.child("questionText").getValue(String.class);
        String oA    = q.child("optionA").getValue(String.class);
        String oB    = q.child("optionB").getValue(String.class);
        String oC    = q.child("optionC").getValue(String.class);
        String oD    = q.child("optionD").getValue(String.class);

        tvQuestion.setText(qText != null ? qText : "Question text missing");
        optA.setText("A.  " + (oA != null ? oA : "—"));
        optB.setText("B.  " + (oB != null ? oB : "—"));
        optC.setText("C.  " + (oC != null ? oC : "—"));
        optD.setText("D.  " + (oD != null ? oD : "—"));

        radioGroup.clearCheck();
        String saved = answers.get(q.getKey());
        if      ("A".equals(saved)) optA.setChecked(true);
        else if ("B".equals(saved)) optB.setChecked(true);
        else if ("C".equals(saved)) optC.setChecked(true);
        else if ("D".equals(saved)) optD.setChecked(true);

        int total = questions.size();
        tvProgress.setText("Question " + (idx + 1) + " of " + total);
        progressBar.setMax(total);
        progressBar.setProgress(idx + 1);

        btnPrev.setVisibility(idx > 0            ? View.VISIBLE : View.GONE);
        btnNext.setVisibility(idx < total - 1    ? View.VISIBLE : View.GONE);
        btnSubmit.setVisibility(idx == total - 1 ? View.VISIBLE : View.GONE);
    }

    private void saveAnswer() {
        if (questions.isEmpty()) return;
        String qId = questions.get(currentIndex).getKey();
        int sel = radioGroup.getCheckedRadioButtonId();
        if      (sel == R.id.optA) answers.put(qId, "A");
        else if (sel == R.id.optB) answers.put(qId, "B");
        else if (sel == R.id.optC) answers.put(qId, "C");
        else if (sel == R.id.optD) answers.put(qId, "D");
    }

    private void setupButtons() {
        btnNext.setOnClickListener(v -> {
            saveAnswer();
            if (currentIndex < questions.size() - 1) {
                currentIndex++;
                showQuestion(currentIndex);
            }
        });

        btnPrev.setOnClickListener(v -> {
            saveAnswer();
            if (currentIndex > 0) {
                currentIndex--;
                showQuestion(currentIndex);
            }
        });

        btnSubmit.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Submit Exam")
                        .setMessage("Are you sure? You cannot change answers after submitting.")
                        .setPositiveButton("Submit", (dialog, which) -> {
                            saveAnswer();
                            submitExam(false);
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    private void startTimer(long millis) {
        timer = new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long left) {
                long m = left / 60000;
                long s = (left % 60000) / 1000;
                tvTimer.setText(
                        String.format(Locale.getDefault(), "%02d:%02d", m, s));
                tvTimer.setTextColor(left < 60000 ? 0xFFE53935 : 0xFFFFD54F);
            }
            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                tvTimer.setTextColor(0xFFE53935);
                submitExam(false);
            }
        }.start();
    }

    private void submitExam(boolean flagged) {
        if (examSubmitted) return;
        examSubmitted = true;
        if (timer != null) timer.cancel();

        Map<String, Object> update = new HashMap<>();
        update.put("answers",        answers);
        update.put("isSubmitted",    true);
        update.put("isFlagged",      flagged);
        update.put("focusLossCount", focusLossCount);
        update.put("submitTime",     ServerValue.TIMESTAMP);

        attemptsRef.updateChildren(update)
                .addOnSuccessListener(v -> {
                    String msg = flagged
                            ? "Exam auto-submitted — suspicious activity flagged."
                            : "Exam submitted successfully!";
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Submit failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }
}