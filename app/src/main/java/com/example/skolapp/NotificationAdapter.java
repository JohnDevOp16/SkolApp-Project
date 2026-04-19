package com.example.skolapp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter
        extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private final List<AppNotification> list;
    private final Context context;

    public NotificationAdapter(List<AppNotification> list, Context context) {
        this.list    = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int vt) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_nottification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppNotification n = list.get(position);

        holder.tvTitle.setText(n.getTitle());
        holder.tvBody.setText(n.getBody());

        // Format date
        String date = new SimpleDateFormat("dd MMM yyyy  HH:mm",
                Locale.getDefault()).format(new Date(n.getTimestamp()));
        holder.tvDate.setText(date);

        // Show link button only if link exists
        if (n.getLink() != null && !n.getLink().isEmpty()) {
            holder.btnOpenLink.setVisibility(View.VISIBLE);
            holder.btnOpenLink.setOnClickListener(v ->
                    context.startActivity(new Intent(
                            Intent.ACTION_VIEW, Uri.parse(n.getLink())))
            );
        } else {
            holder.btnOpenLink.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvBody, tvDate;
        Button   btnOpenLink;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle     = itemView.findViewById(R.id.tvNotifTitle);
            tvBody      = itemView.findViewById(R.id.tvNotifBody);
            tvDate      = itemView.findViewById(R.id.tvNotifDate);
            btnOpenLink = itemView.findViewById(R.id.btnOpenLink);
        }
    }
}