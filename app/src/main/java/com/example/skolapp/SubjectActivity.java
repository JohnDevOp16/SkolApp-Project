package com.example.skolapp;

import android.content.Intent;
import android.os.Bundle;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubjectActivity extends AppCompatActivity {

    private RecyclerView rvSubjects;
    private SubjectAdapter adapter;
    private final List<Subject> subjectList = new ArrayList<>();

    // Add your subjects and their emoji icons here
    // Key = exact subject name used in Firebase, Value = emoji icon
    private final Map<String, String> subjectIcons = new HashMap<String, String>() {{
        put("Chemistry",   "🧪");
        put("Biology",     "🧬");
        put("Physics",     "⚛️");
        put("Mathematics", "📐");
        put("History",     "📜");
        put("Geography",   "🌍");
        put("English",     "📖");
        put("Computer",    "💻");
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        rvSubjects = findViewById(R.id.rvSubjects);
        rvSubjects.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SubjectAdapter(subjectList, subject -> {
            // Pass the selected subject name to QuizesActivity
            Intent intent = new Intent(SubjectActivity.this, QuizesActivity.class);
            intent.putExtra("subject", subject.getName());
            startActivity(intent);
        });

        rvSubjects.setAdapter(adapter);

        // Load subjects dynamically from Firebase by reading distinct subject values
        loadSubjectsFromFirebase();
    }

    private void loadSubjectsFromFirebase() {
        DatabaseReference quizzesRef = FirebaseDatabase.getInstance().getReference("quizzes");

        quizzesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                subjectList.clear();

                // Count questions per subject
                Map<String, Integer> subjectCount = new HashMap<>();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    String subject = ds.child("subject").getValue(String.class);
                    if (subject != null && !subject.isEmpty()) {
                        subjectCount.put(subject, subjectCount.getOrDefault(subject, 0) + 1);
                    }
                }

                // Build subject list
                for (Map.Entry<String, Integer> entry : subjectCount.entrySet()) {
                    String name  = entry.getKey();
                    int count    = entry.getValue();
                    String icon  = subjectIcons.containsKey(name) ? subjectIcons.get(name) : "📝";
                    subjectList.add(new Subject(name, icon, count));
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }
}