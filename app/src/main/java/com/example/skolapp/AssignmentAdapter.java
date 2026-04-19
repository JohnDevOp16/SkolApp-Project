package com.example.skolapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.ViewHolder> {

    private final ArrayList<String> assignments;
    private final OnItemClickListener listener;
    //private final OnDeleteClickListener deleteListener;
    private final OnUploadResponseListener uploadListener; // ← ADDED

    // ── Interfaces ────────────────────────────────────────────────
    public interface OnItemClickListener {
        void onItemClick(String item);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public interface OnUploadResponseListener { // ← ADDED
        void onUploadClick(int position);       // ← int, not String
    }

    // ── Constructor ───────────────────────────────────────────────
    public AssignmentAdapter(ArrayList<String> assignments,
                             OnItemClickListener listener,
                             OnDeleteClickListener deleteListener,
                             OnUploadResponseListener uploadListener) { // ← ADDED
        this.assignments    = assignments;
        this.listener       = listener;
        //this.deleteListener = deleteListener;
        this.uploadListener = uploadListener; // ← ADDED
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assigment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String assignment = assignments.get(position);
        holder.tvUploadName.setText(assignment);

        // Open file
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(assignment);
        });
        holder.btnDownload.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(assignment);
        });
/*
        // Delete
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Assignment")
                    .setMessage("Are you sure you want to delete \"" + assignment + "\"?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (deleteListener != null) {
                            deleteListener.onDeleteClick(holder.getAdapterPosition());
                        }
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
        });*/

        // Upload Response ← ADDED
        holder.btnUploadResponse.setOnClickListener(v -> {
            if (uploadListener != null) {
                uploadListener.onUploadClick(holder.getAdapterPosition()); // ← int
            }
        });
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    // ── ViewHolder ────────────────────────────────────────────────
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView    tvUploadName;
        Button      btnDownload;
        Button      btnUploadResponse; // ← ADDED
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUploadName      = itemView.findViewById(R.id.tvUploadName);
            btnDownload       = itemView.findViewById(R.id.btnDownload);
            btnUploadResponse = itemView.findViewById(R.id.btnUploadResponse); // ← ADDED
           // btnDelete         = itemView.findViewById(R.id.btnDelete);
        }
    }
}