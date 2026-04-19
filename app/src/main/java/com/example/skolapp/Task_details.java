package com.example.skolapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Task_details extends AppCompatActivity {

    TextView tvTaskName, tvUploadDate;
    Button btnDownload, btnUploadResponse;

    private String taskId;
    private String userId;
    private ActivityResultLauncher<String[]> responsePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        tvTaskName   = findViewById(R.id.tvTaskName);
        tvUploadDate = findViewById(R.id.tvUploadDate);
        btnDownload  = findViewById(R.id.btnDownload);
        btnUploadResponse = findViewById(R.id.btnUploadResponse);

        // ── Get data from Intent ──────────────────────────────────
        String taskName   = getIntent().getStringExtra("taskName");
        String fileUrl    = getIntent().getStringExtra("fileUrl");
        String uploadDate = getIntent().getStringExtra("uploadDate");
        taskId            = getIntent().getStringExtra("taskId");
        userId            = getIntent().getStringExtra("userId");

        tvTaskName.setText(taskName != null ? taskName : "No title");
        tvUploadDate.setText("Uploaded: " + (uploadDate != null ? uploadDate : "Unknown date"));

        // ── Download button ───────────────────────────────────────
        btnDownload.setOnClickListener(v -> {
            if (fileUrl != null && !fileUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(fileUrl));
                startActivity(intent);
            } else {
                Toast.makeText(this, "File not available", Toast.LENGTH_SHORT).show();
            }
        });

        // ── Register file picker BEFORE using it ──────────────────
        responsePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            uploadResponse(uri);
                        } catch (SecurityException e) {
                            Toast.makeText(this, "Permission error", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // ── Upload Response button ────────────────────────────────
        btnUploadResponse.setOnClickListener(v -> {
            if (taskId == null || taskId.isEmpty()) {
                Toast.makeText(this, "Task ID missing", Toast.LENGTH_SHORT).show();
                return;
            }
            if (userId == null || userId.isEmpty()) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                return;
            }
            responsePickerLauncher.launch(new String[]{
                    "application/pdf",
                    "application/msword",
                    "image/*"
            });
        });
    }

    private void uploadResponse(Uri uri) {
    }

    // ── Upload response to Firebase ───────────────────────────────
    private void uploadResponse(String taskId, Uri fileUri) {

    }
}