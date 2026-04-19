package com.example.skolapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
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

public class ExamListActivity extends AppCompatActivity {

    private RecyclerView rvExams;
    private EditText etSearch;
    private TextView tvEmpty;

    private ArrayList<ExamModel> allExams = new ArrayList<>();
    private ArrayList<ExamModel> filteredExams = new ArrayList<>();
    private ExamAdapter examAdapter;
    private DatabaseReference examsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_list);

        rvExams   = findViewById(R.id.rvExams);
        etSearch  = findViewById(R.id.etSearch);
        tvEmpty   = findViewById(R.id.tvEmpty);

        examsRef = FirebaseDatabase.getInstance().getReference("exams");

        setupRecyclerView();
        loadExams();
        setupSearch();
    }

    private void setupRecyclerView() {
        examAdapter = new ExamAdapter(filteredExams, exam -> {

            // ── Debug: confirm what is being sent ─────────────────
            Log.d("EXAM_START", "examId:      " + exam.getExamId());
            Log.d("EXAM_START", "title:       " + exam.getTitle());
            Log.d("EXAM_START", "duration:    " + exam.getDurationMinutes());

            Intent intent = new Intent(this, ExamSessionActivity.class);
            intent.putExtra("examId",       exam.getExamId());
            intent.putExtra("examTitle",    exam.getTitle());
            intent.putExtra("examSubject",  exam.getSubject());
            intent.putExtra("durationMins", exam.getDurationMinutes()); // long ✓
            startActivity(intent);
        });
        rvExams.setLayoutManager(new LinearLayoutManager(this));
        rvExams.setAdapter(examAdapter);
    }

    private void loadExams() {
        examsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allExams.clear();

                // ── ADD THIS ──────────────────────────────────────
                Log.d("EXAM_LOAD", "Total exams in Firebase: " + snapshot.getChildrenCount());

                for (DataSnapshot ds : snapshot.getChildren()) {
                    ExamModel exam = ds.getValue(ExamModel.class);

                    // ── ADD THIS ──────────────────────────────────
                    Log.d("EXAM_LOAD", "Raw key: " + ds.getKey());
                    Log.d("EXAM_LOAD", "Exam object null? " + (exam == null));
                    if (exam != null) {
                        Log.d("EXAM_LOAD", "title: "    + exam.getTitle());
                        Log.d("EXAM_LOAD", "subject: "  + exam.getSubject());
                        Log.d("EXAM_LOAD", "duration: " + exam.getDurationMinutes());
                    }

                    if (exam != null) {
                        exam.setExamId(ds.getKey());
                        allExams.add(exam);
                    }
                }

                Log.d("EXAM_LOAD", "allExams size: " + allExams.size());
                filterExams(etSearch.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ExamListActivity.this,
                        "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("EXAM_LOAD", "Firebase error: " + error.getDetails());
            }
        });
    }


           /* @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ExamListActivity.this,
                        "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("ExamList", error.getDetails()); // Check Logcat for exact reason
            }*/

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                filterExams(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterExams(String query) {
        filteredExams.clear();
        String q = query.toLowerCase().trim();
        for (ExamModel exam : allExams) {
            if (q.isEmpty()
                    || exam.getTitle().toLowerCase().contains(q)
                    || exam.getSubject().toLowerCase().contains(q)) {
                filteredExams.add(exam);
            }
        }
        examAdapter.notifyDataSetChanged();
        tvEmpty.setVisibility(filteredExams.isEmpty() ?
                android.view.View.VISIBLE : android.view.View.GONE);
    }
}