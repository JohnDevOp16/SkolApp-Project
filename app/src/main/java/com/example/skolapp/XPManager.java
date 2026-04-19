package com.example.skolapp;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class XPManager {

    private static final int XP_PER_CORRECT = 10;
    private static final int XP_PER_QUIZ    = 5;

    public static void saveQuizResult(Context context, String subject,
                                      int correctCount, int totalCount) {
        // ── Get UID from Firebase Auth ────────────────────────────
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String uid = currentUser.getUid(); // ← clean, no sanitizing needed

        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("userProgress")
                .child(uid);

        int scorePercent = totalCount > 0 ? (correctCount * 100) / totalCount : 0;
        int xpEarned     = (correctCount * XP_PER_CORRECT) + XP_PER_QUIZ;

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                // ── Update totalXP ────────────────────────────────
                Long currentXP = snapshot.child("totalXP").getValue(Long.class);
                long newXP     = (currentXP != null ? currentXP : 0L) + xpEarned;
                userRef.child("totalXP").setValue(newXP);

                // ── Append score to subject list ──────────────────
                List<Long> scores = new ArrayList<>();
                DataSnapshot scoresSnap =
                        snapshot.child("subjectScores").child(subject);
                if (scoresSnap.exists()) {
                    for (DataSnapshot s : scoresSnap.getChildren()) {
                        Long val = s.getValue(Long.class);
                        if (val != null) scores.add(val);
                    }
                }
                scores.add((long) scorePercent);

                // Keep only last 10 scores
                if (scores.size() > 10)
                    scores = scores.subList(scores.size() - 10, scores.size());

                userRef.child("subjectScores").child(subject).setValue(scores);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    public static int getLevel(int totalXP)            { return (totalXP / 100) + 1; }
    public static int getXPInCurrentLevel(int totalXP) { return totalXP % 100; }
    public static int getXPToNextLevel(int totalXP)    { return 100 - (totalXP % 100); }
}