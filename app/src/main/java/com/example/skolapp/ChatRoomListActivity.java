package com.example.skolapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Arrays;
import java.util.List;

public class ChatRoomListActivity extends AppCompatActivity {

    // ── Add or remove subjects here ───────────────────────────────
    private final List<String> chatRooms = Arrays.asList(
            "Mathematics",
            "English",
            "Science",
            "History",
            "Geography",
            "General"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_room_list);

        // ── Auth check ────────────────────────────────────────────
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this,
                    "Please log in first.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, Login_activity.class));
            finish();
            return;
        }

        RecyclerView rvRooms = findViewById(R.id.rvChatRooms);
        rvRooms.setLayoutManager(new LinearLayoutManager(this));

        // Simple inline adapter for the room list
        rvRooms.setAdapter(new RecyclerView.Adapter<RoomViewHolder>() {

            @Override
            public int getItemCount() { return chatRooms.size(); }

            @androidx.annotation.NonNull
            @Override
            public RoomViewHolder onCreateViewHolder(
                    @androidx.annotation.NonNull android.view.ViewGroup parent,
                    int viewType) {
                android.view.View view = android.view.LayoutInflater
                        .from(parent.getContext())
                        .inflate(R.layout.item_chat_room, parent, false);
                return new RoomViewHolder(view);
            }

            @Override
            public void onBindViewHolder(
                    @androidx.annotation.NonNull RoomViewHolder holder,
                    int position) {
                String roomName = chatRooms.get(position);
                holder.tvRoomName.setText(roomName);
                holder.tvRoomSub.setText("Tap to join " + roomName + " chat");

                holder.itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(
                            ChatRoomListActivity.this,
                            ChatActivity.class);
                    intent.putExtra("roomId",   roomName.toLowerCase()
                            .replace(" ", "_"));
                    intent.putExtra("roomName", roomName);
                    startActivity(intent);
                });
            }
        });
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        android.widget.TextView tvRoomName, tvRoomSub;
        RoomViewHolder(android.view.View v) {
            super(v);
            tvRoomName = v.findViewById(R.id.tvRoomName);
            tvRoomSub  = v.findViewById(R.id.tvRoomSubtitle);
        }
    }
}