package com.example.skolapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(
                R.layout.fragment_profile, container, false);

        TextView tvEmail    = view.findViewById(R.id.tvProfileEmail);
        TextView tvInitials = view.findViewById(R.id.tvProfileInitials);
        Button   btnLogout  = view.findViewById(R.id.btnLogout);
        Button   btnPrivacy = view.findViewById(R.id.btnPrivacy);

        // ── Show user info ─────────────────────────────────────────
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String email = user.getEmail();
            tvEmail.setText(email);

            // Show initials from email
            String name     = email != null ? email.split("@")[0] : "U";
            String initials = name.length() >= 2
                    ? (name.substring(0, 1)
                    + name.substring(1, 2)).toUpperCase()
                    : name.toUpperCase();
            tvInitials.setText(initials);
        }

        // ── Logout ─────────────────────────────────────────────────
        btnLogout.setOnClickListener(v ->
                new AlertDialog.Builder(getActivity())
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Logout", (dialog, which) -> {
                            FirebaseAuth.getInstance().signOut();
                            startActivity(new Intent(
                                    getActivity(), Login_activity.class)
                                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                            | Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                            requireActivity().finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );

        // ── Privacy policy ─────────────────────────────────────────
        btnPrivacy.setOnClickListener(v ->
                new AlertDialog.Builder(getActivity())
                        .setTitle("Privacy Policy")
                        .setMessage(
                                "SkolApp Privacy Policy\n\n" +
                                        "1. We collect your email for login purposes only.\n\n" +
                                        "2. Your exam answers and quiz scores are stored " +
                                        "securely in Firebase.\n\n" +
                                        "3. We do not sell or share your data with " +
                                        "third parties.\n\n" +
                                        "4. Chat messages are visible to all users " +
                                        "in the same room.\n\n" +
                                        "5. You can delete your account at any time " +
                                        "by contacting support.\n\n" +
                                        "For questions: thomasijohn447@gmail.com")
                        .setPositiveButton("Close", null)
                        .show()
        );

        return view;
    }
}