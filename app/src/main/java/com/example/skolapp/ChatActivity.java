package com.example.skolapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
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

public class ChatActivity extends AppCompatActivity {

    private RecyclerView     rvMessages;
    private EditText         etMessage;
    private ImageButton      btnSend;
    private TextView         tvRoomTitle;

    private ChatAdapter      chatAdapter;
    private List<ChatMessage> messageList = new ArrayList<>();

    private DatabaseReference messagesRef;
    private FirebaseUser      currentUser;
    private String            roomId, roomName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // ── Get room info from intent ──────────────────────────────
        roomId   = getIntent().getStringExtra("roomId");
        roomName = getIntent().getStringExtra("roomName");

        // ── Auth ──────────────────────────────────────────────────
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this,
                    "Please log in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ── Views ─────────────────────────────────────────────────
        rvMessages  = findViewById(R.id.rvMessages);
        etMessage   = findViewById(R.id.etMessage);
        btnSend     = findViewById(R.id.btnSend);
        tvRoomTitle = findViewById(R.id.tvRoomTitle);

        tvRoomTitle.setText(roomName);

        // ── RecyclerView ──────────────────────────────────────────
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // newest messages at bottom
        rvMessages.setLayoutManager(layoutManager);
        chatAdapter = new ChatAdapter(messageList);
        rvMessages.setAdapter(chatAdapter);

        // ── Firebase reference ────────────────────────────────────
        messagesRef = FirebaseDatabase.getInstance()
                .getReference("chats/" + roomId + "/messages");

        loadMessages();
        setupSendButton();
    }

    private void loadMessages() {
        messagesRef.orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        messageList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            ChatMessage msg = ds.getValue(ChatMessage.class);
                            if (msg != null) {
                                msg.setMessageId(ds.getKey());
                                messageList.add(msg);
                            }
                        }
                        chatAdapter.notifyDataSetChanged();
                        // Scroll to latest message
                        if (!messageList.isEmpty()) {
                            rvMessages.scrollToPosition(
                                    messageList.size() - 1);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ChatActivity.this,
                                "Failed to load messages: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupSendButton() {
        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (TextUtils.isEmpty(text)) return;

            sendMessage(text);
            etMessage.setText(""); // clear input
        });
    }

    private void sendMessage(String text) {
        String messageId = messagesRef.push().getKey();
        if (messageId == null) return;

        ChatMessage msg = new ChatMessage(
                currentUser.getUid(),
                currentUser.getEmail(),
                text,
                System.currentTimeMillis()
        );

        messagesRef.child(messageId).setValue(msg)
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to send: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
    }
}