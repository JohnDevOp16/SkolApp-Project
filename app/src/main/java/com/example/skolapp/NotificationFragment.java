package com.example.skolapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class NotificationFragment extends Fragment {

    private RecyclerView rvNotifications;
    private TextView tvEmpty;
    private NotificationAdapter notifAdapter;
    private final List<AppNotification> notifList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(
                R.layout.fragment_notification, container, false);

        rvNotifications = view.findViewById(R.id.rvNotifications);
        tvEmpty         = view.findViewById(R.id.tvNoNotifications);

        rvNotifications.setLayoutManager(new LinearLayoutManager(getContext()));
        notifAdapter = new NotificationAdapter(notifList, getContext());
        rvNotifications.setAdapter(notifAdapter);

        loadNotifications();
        return view;
    }

    private void loadNotifications() {
        FirebaseDatabase.getInstance()
                .getReference("notification")
                .orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        notifList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            AppNotification n =
                                    ds.getValue(AppNotification.class);
                            if (n != null) notifList.add(0, n); // newest first
                        }
                        notifAdapter.notifyDataSetChanged();
                        tvEmpty.setVisibility(
                                notifList.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(),
                                "Failed to load notifications",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}