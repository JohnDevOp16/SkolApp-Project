package com.example.skolapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TaskActivity extends AppCompatActivity {

    private String currentUploadTaskId;
    private ActivityResultLauncher<String[]> responsePickerLauncher;
    private ActivityResultLauncher<String[]> filePickerLauncher;

    private RecyclerView rvAssignments;
    private TextView tvEmptyState;
    private FloatingActionButton fabUpload;

    private ArrayList<String> assignmentNames;
    private ArrayList<String> assignmentFileUrls;
    private ArrayList<String> assignmentTaskIds;
    private AssignmentAdapter adapter;

    private Uri selectedFileUri;
    private DatabaseReference tasksDbRef;
    private String currentUserId; // ← Firebase Auth UID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);

        // ── Auth check ────────────────────────────────────────────
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this,
                    "Please log in first.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, Login_activity.class));
            finish();
            return;
        }
        currentUserId = currentUser.getUid(); // ← clean UID, no sanitizing needed

        // ── Views ─────────────────────────────────────────────────
        rvAssignments = findViewById(R.id.rvAssignments);
        fabUpload     = findViewById(R.id.fabUpload);
        tvEmptyState  = findViewById(R.id.tvEmptyState);

        rvAssignments.setLayoutManager(new LinearLayoutManager(this));

        assignmentNames    = new ArrayList<>();
        assignmentFileUrls = new ArrayList<>();
        assignmentTaskIds  = new ArrayList<>();

        tasksDbRef = FirebaseDatabase.getInstance().getReference("tasks");

        // ── Setup in correct order ────────────────────────────────
        setupResponsePicker();
        setupFilePicker();
        setupRecyclerView();
        retrieveTasksFromFirebase();

        fabUpload.setOnClickListener(view -> filePickerLauncher.launch(new String[]{
                "application/pdf",
                "application/msword",
                "image/*"
        }));
    }

    // ── File picker for admin uploading a task ────────────────────
    private void setupFilePicker() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            selectedFileUri = uri;
                            promptForAssignmentName();
                        } catch (SecurityException e) {
                            Toast.makeText(this,
                                    "Failed to get file permission.",
                                    Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(this,
                                "No file selected.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    // ── Response picker for student submitting response ───────────
    private void setupResponsePicker() {
        responsePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null && currentUploadTaskId != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            uploadResponse(currentUploadTaskId, uri);
                        } catch (SecurityException e) {
                            Toast.makeText(this,
                                    "Permission error.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    // ── RecyclerView ──────────────────────────────────────────────
    private void setupRecyclerView() {
        adapter = new AssignmentAdapter(
                assignmentNames,

                // 1. Open / Download file
                item -> {
                    int position = assignmentNames.indexOf(item);
                    if (position != -1 && position < assignmentFileUrls.size()) {
                        String url = assignmentFileUrls.get(position);
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        Uri uri = Uri.parse(url);

                        if (url.contains(".pdf") || url.contains("alt=media")) {
                            intent.setDataAndType(uri, "application/pdf");
                        } else {
                            intent.setData(uri);
                        }
                        intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        try {
                            startActivity(intent);
                        } catch (android.content.ActivityNotFoundException e) {
                            startActivity(new Intent(Intent.ACTION_VIEW, uri));
                            Toast.makeText(this,
                                    "Opening in browser...",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                },

                // 2. Delete task
                position -> {
                    if (position < assignmentTaskIds.size()) {
                        String taskId = assignmentTaskIds.get(position);
                        tasksDbRef.child(taskId).removeValue()
                                .addOnSuccessListener(aVoid ->
                                        Toast.makeText(this,
                                                "Assignment deleted.",
                                                Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                "Delete failed: " + e.getMessage(),
                                                Toast.LENGTH_SHORT).show());
                    }
                },

                // 3. Upload student response
                position -> {
                    if (position < assignmentTaskIds.size()) {
                        pickResponseFile(assignmentTaskIds.get(position));
                    }
                }
        );

        rvAssignments.setAdapter(adapter);
    }

    // ── Load tasks from Firebase ──────────────────────────────────
    private void retrieveTasksFromFirebase() {
        tasksDbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                assignmentNames.clear();
                assignmentFileUrls.clear();
                assignmentTaskIds.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    String name    = ds.child("name").getValue(String.class);
                    String fileUrl = ds.child("fileUrl").getValue(String.class);
                    String taskId  = ds.getKey();

                    if (name != null && fileUrl != null && taskId != null) {
                        assignmentNames.add(name);
                        assignmentFileUrls.add(fileUrl);
                        assignmentTaskIds.add(taskId);
                    }
                }

                adapter.notifyDataSetChanged();
                tvEmptyState.setVisibility(
                        assignmentNames.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TaskActivity.this,
                        "Failed to load tasks: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ── Pick response file for a specific task ────────────────────
    public void pickResponseFile(String taskId) {
        currentUploadTaskId = taskId;
        responsePickerLauncher.launch(new String[]{
                "application/pdf",
                "application/msword",
                "image/*"
        });
    }

    // ── Upload student response tied to taskId + Firebase UID ─────
    private void uploadResponse(String taskId, Uri fileUri) {
        Toast.makeText(this, "Uploading response...", Toast.LENGTH_SHORT).show();

        String fileName = UUID.randomUUID().toString();
        StorageReference ref = FirebaseStorage.getInstance()
                .getReference("responses/tasks/" + taskId
                        + "/" + currentUserId + "/" + fileName);

        ref.putFile(fileUri)
                .addOnSuccessListener(snap ->
                        ref.getDownloadUrl().addOnSuccessListener(url -> {
                            DatabaseReference responseRef = FirebaseDatabase.getInstance()
                                    .getReference("responses/tasks/"
                                            + taskId + "/" + currentUserId);

                            Map<String, Object> responseData = new HashMap<>();
                            responseData.put("fileUrl",     url.toString());
                            responseData.put("submittedAt", ServerValue.TIMESTAMP);
                            responseData.put("userId",      currentUserId);
                            responseData.put("taskId",      taskId);
                            responseData.put("status",      "Submitted");

                            responseRef.setValue(responseData)
                                    .addOnSuccessListener(v ->
                                            Toast.makeText(this,
                                                    "Response submitted!",
                                                    Toast.LENGTH_LONG).show())
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this,
                                                    "Failed to save: " + e.getMessage(),
                                                    Toast.LENGTH_SHORT).show());
                        }))
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Upload failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    // ── Admin: prompt for task name then upload ───────────────────
    private void promptForAssignmentName() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Assignment Name");

        final EditText input = new EditText(this);
        input.setHint("e.g., Chapter 5 Homework");
        builder.setView(input);

        builder.setPositiveButton("Upload", (dialog, which) -> {
            String assignmentName = input.getText().toString().trim();
            if (!assignmentName.isEmpty() && selectedFileUri != null) {
                uploadFileToStorage(assignmentName, selectedFileUri);
            } else {
                Toast.makeText(this,
                        "Assignment name cannot be empty.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // ── Admin: upload task file to Storage ───────────────────────
    private void uploadFileToStorage(String assignmentName, Uri fileUri) {
        Toast.makeText(this, "Uploading...", Toast.LENGTH_LONG).show();

        String fileName = UUID.randomUUID().toString();
        StorageReference storageRef = FirebaseStorage.getInstance()
                .getReference("assignments/" + fileName);

        storageRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot ->
                        storageRef.getDownloadUrl()
                                .addOnSuccessListener(downloadUrl ->
                                        saveTaskToDatabase(
                                                assignmentName,
                                                downloadUrl.toString())))
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Upload failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    // ── Admin: save task metadata to Realtime DB ──────────────────
    private void saveTaskToDatabase(String name, String fileUrl) {
        String taskId = tasksDbRef.push().getKey();
        Task newTask  = new Task(name, fileUrl);

        if (taskId != null) {
            tasksDbRef.child(taskId).setValue(newTask)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this,
                                    "Assignment uploaded successfully!",
                                    Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Failed to save task details.",
                                    Toast.LENGTH_SHORT).show());
        }
    }
}