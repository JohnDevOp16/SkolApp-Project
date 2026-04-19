package com.example.skolapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity {

    private static final String TAG = "ProgressActivity";

    private CircularProgressView xpRing;
    private TextView tvLevelTitle, tvXP, tvXPToNext;
    private TextView tvStrengthSubject, tvStrengthScore;
    private TextView tvWeaknessSubject, tvWeaknessScore;
    private RecyclerView rvMastery;

    private MasteryAdapter masteryAdapter;
    private final List<MasteryAdapter.SubjectStat> statList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        xpRing            = findViewById(R.id.xpRing);
        tvLevelTitle      = findViewById(R.id.tvLevelTitle);
        tvXP              = findViewById(R.id.tvXP);
        tvXPToNext        = findViewById(R.id.tvXPToNext);
        tvStrengthSubject = findViewById(R.id.tvStrengthSubject);
        tvStrengthScore   = findViewById(R.id.tvStrengthScore);
        tvWeaknessSubject = findViewById(R.id.tvWeaknessSubject);
        tvWeaknessScore   = findViewById(R.id.tvWeaknessScore);
        rvMastery         = findViewById(R.id.rvSubjectMastery);

        rvMastery.setLayoutManager(new LinearLayoutManager(this));
        masteryAdapter = new MasteryAdapter(statList);
        rvMastery.setAdapter(masteryAdapter);

        xpRing.setColors(
                Color.parseColor("#2A2A3E"),
                Color.parseColor("#7B7FFF"));
        xpRing.setStrokeWidth(20f);

        // ── Auth check ────────────────────────────────────────────
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this,
                    "Please log in first.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, Login_activity.class));
            finish();
            return;
        }

        String uid = currentUser.getUid();
        Log.d(TAG, "Loading progress for UID: " + uid);
        loadProgressFromFirebase(uid);
    }

    private void showDefaultState() {
        tvLevelTitle.setText("LEVEL 1 STUDENT");
        tvXP.setText("0");
        tvXPToNext.setText("100 XP to Level 2");
        tvStrengthSubject.setText("No data yet");
        tvStrengthScore.setText("—");
        tvWeaknessSubject.setText("No data yet");
        tvWeaknessScore.setText("—");
        xpRing.setProgress(0f, 100f);
    }

    private void loadProgressFromFirebase(String uid) {
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("userProgress")
                .child(uid); // ← UID directly, no email sanitizing

        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    showDefaultState();
                    Toast.makeText(ProgressActivity.this,
                            "Complete a quiz to start earning XP!",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                // ── XP & Level ────────────────────────────────────
                Long xpValue  = snapshot.child("totalXP").getValue(Long.class);
                long totalXP  = xpValue != null ? xpValue : 0L;

                int level     = XPManager.getLevel((int) totalXP);
                int xpInLevel = XPManager.getXPInCurrentLevel((int) totalXP);
                int xpToNext  = XPManager.getXPToNextLevel((int) totalXP);

                tvLevelTitle.setText("LEVEL " + level + " STUDENT");
                tvXP.setText(String.valueOf(totalXP));
                tvXPToNext.setText(xpToNext + " XP to Level " + (level + 1));
                xpRing.setProgress(xpInLevel, 100f);

                // ── Subject scores ────────────────────────────────
                statList.clear();
                String bestSubject  = null, worstSubject = null;
                double bestAvg = -1, worstAvg = 101;

                for (DataSnapshot subjectSnap :
                        snapshot.child("subjectScores").getChildren()) {

                    String subjectName = subjectSnap.getKey();
                    List<Long> scores  = new ArrayList<>();

                    for (DataSnapshot s : subjectSnap.getChildren()) {
                        Long val = s.getValue(Long.class);
                        if (val != null) scores.add(val);
                    }

                    if (!scores.isEmpty()) {
                        MasteryAdapter.SubjectStat stat =
                                new MasteryAdapter.SubjectStat(subjectName, scores);
                        statList.add(stat);

                        if (stat.average > bestAvg) {
                            bestAvg     = stat.average;
                            bestSubject = subjectName;
                        }
                        if (stat.average < worstAvg) {
                            worstAvg     = stat.average;
                            worstSubject = subjectName;
                        }
                    }
                }

                masteryAdapter.notifyDataSetChanged();

                // ── Strength & Weakness ───────────────────────────
                if (bestSubject != null) {
                    tvStrengthSubject.setText(bestSubject);
                    tvStrengthScore.setText(
                            String.format(Locale.getDefault(), "%.0f%% Avg", bestAvg));
                }

                if (worstSubject != null && !worstSubject.equals(bestSubject)) {
                    tvWeaknessSubject.setText(worstSubject);
                    tvWeaknessScore.setText(
                            String.format(Locale.getDefault(), "%.0f%% Avg", worstAvg));
                } else {
                    tvWeaknessSubject.setText("Keep taking quizzes!");
                    tvWeaknessScore.setText("—");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProgressActivity.this,
                        "Failed to load: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}