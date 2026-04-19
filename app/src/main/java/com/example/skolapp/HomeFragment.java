package com.example.skolapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class HomeFragment extends Fragment {

    private CardView taskCard, quizesCard, progressCard,
            chatCard, reportCard, helpCard;
    private SearchView searchView;
    private TextView welcomeText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        welcomeText  = view.findViewById(R.id.welcomeText);
        searchView   = view.findViewById(R.id.srchBar);
        taskCard     = view.findViewById(R.id.tastCard);
        quizesCard   = view.findViewById(R.id.quizesCard);
        progressCard = view.findViewById(R.id.progressCard);
        chatCard     = view.findViewById(R.id.chatCard);
        reportCard   = view.findViewById(R.id.reportCard);
        helpCard     = view.findViewById(R.id.helpCard);

        // ── Show logged in email ───────────────────────────────────
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            String name = user.getEmail().split("@")[0];
            welcomeText.setText("Welcome\n" + name);
        }

        // ── Card clicks ───────────────────────────────────────────
        taskCard.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), TaskEntryActivity.class)));

        quizesCard.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), SubjectActivity.class)));

        progressCard.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), ProgressActivity.class)));

        chatCard.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), ChatRoomListActivity.class)));

        reportCard.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), ReportCardActivity.class)));

        helpCard.setOnClickListener(v -> {
            String phone         = "+255621283308";
            String contactEmail  = "thomasijohn447@gmail.com";
            new AlertDialog.Builder(getActivity())
                    .setTitle("Contact Me")
                    .setMessage("Choose your preferred way to contact Assistants:")
                    .setPositiveButton("Call", (dialog, which) ->
                            startActivity(new Intent(Intent.ACTION_DIAL,
                                    Uri.parse("tel:" + phone))))
                    .setNegativeButton("WhatsApp", (dialog, which) ->
                            startActivity(new Intent(Intent.ACTION_VIEW,
                                    Uri.parse("https://wa.me/"
                                            + phone.replace("+", "")))))
                    .setNeutralButton("Email", (dialog, which) -> {
                        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                        emailIntent.setData(Uri.parse("mailto:" + contactEmail));
                        startActivity(emailIntent);
                    })
                    .show();
        });

        // ── Search filter ─────────────────────────────────────────
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                filterCards(newText);
                return false;
            }
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterCards(query);
                return false;
            }
        });

        return view;
    }

    private void filterCards(String text) {
        if (text.isEmpty()) {
            taskCard.setVisibility(View.VISIBLE);
            quizesCard.setVisibility(View.VISIBLE);
            reportCard.setVisibility(View.VISIBLE);
            progressCard.setVisibility(View.VISIBLE);
            chatCard.setVisibility(View.VISIBLE);
            helpCard.setVisibility(View.VISIBLE);
            return;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        taskCard.setVisibility(
                lower.contains("task") ? View.VISIBLE : View.GONE);
        quizesCard.setVisibility(
                lower.contains("quiz") || lower.contains("exam")
                        ? View.VISIBLE : View.GONE);
        reportCard.setVisibility(
                lower.contains("report") ? View.VISIBLE : View.GONE);
        progressCard.setVisibility(
                lower.contains("progr") ? View.VISIBLE : View.GONE);
        chatCard.setVisibility(
                lower.contains("chat") ? View.VISIBLE : View.GONE);
        helpCard.setVisibility(
                lower.contains("help") || lower.contains("support")
                        ? View.VISIBLE : View.GONE);
    }
}