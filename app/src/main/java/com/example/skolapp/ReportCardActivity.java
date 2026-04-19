package com.example.skolapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportCardActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST = 101;

    private TextView tvProfileInitials, tvStudentName, tvStudentLevel;
    private TextView tvTotalQuizzes, tvAverageScore, tvLevelXP;
    private RecyclerView rvGrades;
    private MaterialButton btnGeneratePDF;

    private GradeAdapter gradeAdapter;
    private final List<GradeAdapter.SubjectGrade> gradeList = new ArrayList<>();

    private String studentEmail = "";
    private String studentUid   = "";
    private int    totalXP      = 0;
    private int    level        = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        tvProfileInitials = findViewById(R.id.tvProfileInitials);
        tvStudentName     = findViewById(R.id.tvStudentName);
        tvStudentLevel    = findViewById(R.id.tvStudentLevel);
        tvTotalQuizzes    = findViewById(R.id.tvTotalQuizzes);
        tvAverageScore    = findViewById(R.id.tvAverageScore);
        tvLevelXP         = findViewById(R.id.tvLevelXP);
        rvGrades          = findViewById(R.id.rvGrades);
        btnGeneratePDF    = findViewById(R.id.btnGeneratePDF);

        rvGrades.setLayoutManager(new LinearLayoutManager(this));
        gradeAdapter = new GradeAdapter(gradeList);
        rvGrades.setAdapter(gradeAdapter);

        // ── Auth check ────────────────────────────────────────────
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this,
                    "Please log in first.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login_activity.class));
            finish();
            return;
        }

        studentUid   = currentUser.getUid();
        studentEmail = currentUser.getEmail() != null
                ? currentUser.getEmail() : "student";

        // ── Display initials and name ─────────────────────────────
        tvProfileInitials.setText(getInitials(studentEmail));
        tvStudentName.setText(studentEmail.split("@")[0].toUpperCase());

        loadReportData();

        btnGeneratePDF.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                            PERMISSION_REQUEST);
                    return;
                }
            }
            generatePDF();
        });
    }

    private String getInitials(String email) {
        String name    = email.split("@")[0];
        String[] parts = name.split("[._]");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1)
                    + parts[1].substring(0, 1)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private void loadReportData() {
        // ── Use UID directly as Firebase key ─────────────────────
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("userProgress")
                .child(studentUid);

        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(ReportCardActivity.this,
                            "No data yet. Complete some quizzes first!",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                // ── XP & Level ────────────────────────────────────
                Long xpVal = snapshot.child("totalXP").getValue(Long.class);
                totalXP = xpVal != null ? xpVal.intValue() : 0;
                level   = XPManager.getLevel(totalXP);
                int xpInLevel   = XPManager.getXPInCurrentLevel(totalXP);
                int xpNextLevel = xpInLevel + XPManager.getXPToNextLevel(totalXP);

                tvStudentLevel.setText("LVL " + level + " STUDENT");
                tvLevelXP.setText("Level XP: " + xpInLevel + " / " + xpNextLevel);

                // ── Subject grades ────────────────────────────────
                gradeList.clear();
                int totalQuizzes  = 0;
                double totalAvgSum = 0;

                for (DataSnapshot subjectSnap :
                        snapshot.child("subjectScores").getChildren()) {

                    String subjectName = subjectSnap.getKey();
                    List<Long> scores  = new ArrayList<>();

                    for (DataSnapshot s : subjectSnap.getChildren()) {
                        Long val = s.getValue(Long.class);
                        if (val != null) scores.add(val);
                    }

                    if (!scores.isEmpty()) {
                        long sum = 0;
                        for (long sc : scores) sum += sc;
                        double avg = (double) sum / scores.size();

                        gradeList.add(new GradeAdapter.SubjectGrade(
                                subjectName, avg, scores.size()));
                        totalQuizzes += scores.size();
                        totalAvgSum  += avg;
                    }
                }

                gradeAdapter.notifyDataSetChanged();

                // ── Summary stats ─────────────────────────────────
                double overallAvg = gradeList.isEmpty()
                        ? 0 : totalAvgSum / gradeList.size();

                tvTotalQuizzes.setText("Total Quizzes: " + totalQuizzes);
                tvAverageScore.setText(String.format(
                        Locale.getDefault(),
                        "Average Score: %.1f%%", overallAvg));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ReportCardActivity.this,
                        "Failed to load: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generatePDF() {
        if (gradeList.isEmpty()) {
            Toast.makeText(this,
                    "No data to generate report!", Toast.LENGTH_SHORT).show();
            return;
        }

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint   = new Paint();
        paint.setAntiAlias(true);

        int pageWidth = 595;
        int margin    = 48;
        int y         = 0;

        // ── Header ────────────────────────────────────────────────
        paint.setColor(Color.parseColor("#1A237E"));
        canvas.drawRect(0, 0, pageWidth, 130, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(22f);
        paint.setFakeBoldText(true);
        canvas.drawText("SKOLAPP", margin, 50, paint);

        paint.setTextSize(13f);
        paint.setFakeBoldText(false);
        canvas.drawText("OFFICIAL STUDENT REPORT CARD", margin, 72, paint);

        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(new Date());
        paint.setTextSize(11f);
        paint.setColor(Color.parseColor("#90CAF9"));
        canvas.drawText("Generated: " + date, margin, 92, paint);

        y = 155;

        // ── Student info ──────────────────────────────────────────
        paint.setColor(Color.parseColor("#F5F5F5"));
        canvas.drawRect(margin, y - 20, pageWidth - margin, y + 80, paint);

        paint.setColor(Color.parseColor("#1A237E"));
        paint.setTextSize(16f);
        paint.setFakeBoldText(true);
        canvas.drawText(studentEmail.split("@")[0].toUpperCase(),
                margin + 12, y + 8, paint);

        paint.setColor(Color.parseColor("#3949AB"));
        paint.setTextSize(11f);
        paint.setFakeBoldText(false);
        canvas.drawText("Level " + level + " Student", margin + 12, y + 26, paint);

        paint.setColor(Color.parseColor("#424242"));
        paint.setTextSize(10f);
        canvas.drawText("Total XP: " + totalXP, margin + 12,  y + 50, paint);
        canvas.drawText("Level: "   + level,     margin + 150, y + 50, paint);

        y += 110;

        // ── Grades table header ───────────────────────────────────
        paint.setColor(Color.parseColor("#1A237E"));
        paint.setTextSize(13f);
        paint.setFakeBoldText(true);
        canvas.drawText("SUBJECT GRADE BREAKDOWN", margin, y, paint);

        y += 16;

        paint.setColor(Color.parseColor("#E8EAF6"));
        canvas.drawRect(margin, y, pageWidth - margin, y + 28, paint);

        paint.setColor(Color.parseColor("#1A237E"));
        paint.setTextSize(10f);
        paint.setFakeBoldText(true);
        canvas.drawText("SUBJECT",   margin + 8,   y + 18, paint);
        canvas.drawText("AVG SCORE", margin + 200, y + 18, paint);
        canvas.drawText("QUIZZES",   margin + 310, y + 18, paint);
        canvas.drawText("GRADE",     margin + 400, y + 18, paint);

        y += 28;

        // ── Grade rows ────────────────────────────────────────────
        paint.setFakeBoldText(false);
        for (int i = 0; i < gradeList.size(); i++) {
            GradeAdapter.SubjectGrade g = gradeList.get(i);

            paint.setColor(i % 2 == 0
                    ? Color.parseColor("#FAFAFA")
                    : Color.WHITE);
            canvas.drawRect(margin, y, pageWidth - margin, y + 30, paint);

            paint.setColor(Color.parseColor("#212121"));
            paint.setTextSize(11f);
            canvas.drawText(g.subject, margin + 8, y + 20, paint);
            canvas.drawText(
                    String.format("%.1f%%", g.average), margin + 200, y + 20, paint);
            canvas.drawText(
                    String.valueOf(g.quizCount),         margin + 320, y + 20, paint);

            RectF badgeRect = new RectF(
                    margin + 390, y + 4, margin + 430, y + 26);
            paint.setColor(getBadgeColor(g.average));
            canvas.drawRoundRect(badgeRect, 6f, 6f, paint);

            paint.setColor(Color.WHITE);
            paint.setFakeBoldText(true);
            paint.setTextSize(11f);
            String gradeLetter = g.getGradeLetter();
            float textW = paint.measureText(gradeLetter);
            canvas.drawText(gradeLetter,
                    badgeRect.left + (badgeRect.width() - textW) / 2,
                    y + 19, paint);
            paint.setFakeBoldText(false);

            y += 30;
        }

        // ── Divider ───────────────────────────────────────────────
        paint.setColor(Color.parseColor("#E0E0E0"));
        canvas.drawRect(margin, y + 10, pageWidth - margin, y + 11, paint);
        y += 30;

        // ── Performance comment ───────────────────────────────────
        paint.setColor(Color.parseColor("#1A237E"));
        paint.setTextSize(12f);
        paint.setFakeBoldText(true);
        canvas.drawText("PERFORMANCE COMMENT", margin, y, paint);
        y += 20;

        paint.setColor(Color.parseColor("#424242"));
        paint.setTextSize(10f);
        paint.setFakeBoldText(false);
        String comment = generateComment();
        String[] words = comment.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            if (paint.measureText(line + word + " ") > pageWidth - margin * 2) {
                canvas.drawText(line.toString(), margin, y, paint);
                y += 16;
                line = new StringBuilder();
            }
            line.append(word).append(" ");
        }
        if (line.length() > 0) {
            canvas.drawText(line.toString(), margin, y, paint);
        }

        // ── Footer ────────────────────────────────────────────────
        paint.setColor(Color.parseColor("#1A237E"));
        canvas.drawRect(0, 800, pageWidth, 842, paint);
        paint.setColor(Color.WHITE);
        paint.setTextSize(9f);
        canvas.drawText("Generated by SkolApp  •  " + date, margin, 825, paint);

        document.finishPage(page);

        // ── Save file ─────────────────────────────────────────────
        try {
            File dir;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                dir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            } else {
                dir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOCUMENTS);
            }
            if (dir != null && !dir.exists()) dir.mkdirs();

            String fileName = "ReportCard_"
                    + studentEmail.split("@")[0] + "_"
                    + date.replace(" ", "_") + ".pdf";
            File file = new File(dir, fileName);
            document.writeTo(new FileOutputStream(file));
            document.close();

            Toast.makeText(this,
                    "PDF saved: " + fileName, Toast.LENGTH_LONG).show();
            sharePDF(file);

        } catch (Exception e) {
            document.close();
            Toast.makeText(this,
                    "Failed to save PDF: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void sharePDF(File file) {
        Uri uri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".provider",
                file);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Student Report Card");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, "Share Report Card"));
    }

    private int getBadgeColor(double avg) {
        if (avg >= 80) return Color.parseColor("#2E7D32");
        if (avg >= 60) return Color.parseColor("#F57F17");
        if (avg >= 50) return Color.parseColor("#E65100");
        return Color.parseColor("#B71C1C");
    }

    private String generateComment() {
        if (gradeList.isEmpty()) return "No quiz data available yet.";

        String best = null, worst = null;
        double bestAvg = -1, worstAvg = 101;

        for (GradeAdapter.SubjectGrade g : gradeList) {
            if (g.average > bestAvg)  { bestAvg  = g.average; best  = g.subject; }
            if (g.average < worstAvg) { worstAvg = g.average; worst = g.subject; }
        }

        double overall = 0;
        for (GradeAdapter.SubjectGrade g : gradeList) overall += g.average;
        overall /= gradeList.size();

        String performance = overall >= 80 ? "excellent"
                : overall >= 60 ? "satisfactory" : "needs improvement";

        return "Overall performance is " + performance
                + " with an average of "
                + String.format("%.1f%%", overall) + ". "
                + (best != null ? "Strongest subject: " + best
                + String.format(" (%.1f%%)", bestAvg) + ". " : "")
                + (worst != null && !worst.equals(best) ? "Needs focus: " + worst
                + String.format(" (%.1f%%)", worstAvg) + ". " : "")
                + "Keep up the hard work and continue practicing regularly.";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            generatePDF();
        }
    }
}