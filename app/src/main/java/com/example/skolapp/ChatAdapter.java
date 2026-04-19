package com.example.skolapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private static final int VIEW_SENT     = 1;
    private static final int VIEW_RECEIVED = 2;

    private final List<ChatMessage> messages;
    private final String currentUserId;

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages      = messages;
        this.currentUserId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getSenderId().equals(currentUserId)
                ? VIEW_SENT : VIEW_RECEIVED;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);

        holder.tvMessage.setText(msg.getMessage());

        // Show only username part of email
        String email    = msg.getSenderEmail();
        String username = email != null && email.contains("@")
                ? email.split("@")[0] : email;
        holder.tvSender.setText(username);

        // Format timestamp
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date(msg.getTimestamp()));
        holder.tvTime.setText(time);

        // Align sent messages right, received left
        boolean isSent = msg.getSenderId().equals(currentUserId);
        holder.tvSender.setVisibility(isSent ? View.GONE : View.VISIBLE);

        // Align the bubble
        ViewGroup.MarginLayoutParams params =
                (ViewGroup.MarginLayoutParams) holder.itemView.getLayoutParams();
        if (isSent) {
            params.leftMargin  = 80;
            params.rightMargin = 8;
        } else {
            params.leftMargin  = 8;
            params.rightMargin = 80;
        }
        holder.itemView.setLayoutParams(params);
    }

    @Override
    public int getItemCount() { return messages.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvSender, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvSender  = itemView.findViewById(R.id.tvSender);
            tvTime    = itemView.findViewById(R.id.tvTime);
        }
    }
}