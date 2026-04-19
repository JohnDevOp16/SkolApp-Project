package com.example.skolapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class QuizesActivity extends AppCompatActivity {

    RecyclerView rvQuizes;
    TextView tvScore, tvTitleQuiz, tvEmpty;
    List<Quiz> quizList;
    QuizesAdapter adapter;
    DatabaseReference databaseQuizzes;

    private int score        = 0;
    private int answeredCount = 0;
    private String selectedSubject = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quizes);

        rvQuizes    = findViewById(R.id.rvquiz);
        tvScore     = findViewById(R.id.tvScore);
        tvTitleQuiz = findViewById(R.id.tvTitleQuiz);
        tvEmpty     = findViewById(R.id.tvEmptyQuiz);

        selectedSubject = getIntent().getStringExtra("subject");
        if (selectedSubject == null) selectedSubject = "";

        tvTitleQuiz.setText(selectedSubject + " Quiz");

        rvQuizes.setLayoutManager(new LinearLayoutManager(this));
        quizList = new ArrayList<>();

        adapter = new QuizesAdapter(this, quizList, wasCorrect -> {
            answeredCount++;
            if (wasCorrect) score++;
            tvScore.setText("Score: " + score + "/" + answeredCount);

            // ✅ When ALL questions answered → save to Firebase for progress tracking
            if (answeredCount == quizList.size()) {
                // ✅ Pass context so XPManager can read email from SQLite session
                XPManager.saveQuizResult(QuizesActivity.this, selectedSubject, score, quizList.size());
                Toast.makeText(this,
                        "Quiz done! +" + (score * 10 + 5) + " XP earned 🎉",
                        Toast.LENGTH_LONG).show();
            }
        });

        rvQuizes.setAdapter(adapter);
        loadQuizzesBySubject();
    }

    private void loadQuizzesBySubject() {
        databaseQuizzes = FirebaseDatabase.getInstance().getReference("quizzes");

        databaseQuizzes.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                quizList.clear();
                score         = 0;
                answeredCount = 0;
                tvScore.setText("Score: 0");

                for (DataSnapshot quizSnapshot : snapshot.getChildren()) {
                    String subjectInDb = quizSnapshot.child("subject").getValue(String.class);

                    if (subjectInDb != null &&
                            subjectInDb.trim().equalsIgnoreCase(selectedSubject.trim())) {
                        Quiz quiz = quizSnapshot.getValue(Quiz.class);
                        if (quiz != null) quizList.add(quiz);
                    }
                }

                adapter.notifyDataSetChanged();

                if (quizList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvQuizes.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    rvQuizes.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(QuizesActivity.this,
                        "Failed to load: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}