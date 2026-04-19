package com.example.skolapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class TaskEntryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_entry);

        CardView cardDailyTasks = findViewById(R.id.cardDailyTasks);
        CardView cardExamChamber = findViewById(R.id.cardExamChamber);

        cardDailyTasks.setOnClickListener(v ->
                startActivity(new Intent(this, TaskActivity.class))  // your existing one
        );

        cardExamChamber.setOnClickListener(v ->
                startActivity(new Intent(this, ExamListActivity.class))
        );
    }
}