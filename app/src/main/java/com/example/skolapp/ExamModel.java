package com.example.skolapp;

public class ExamModel {
    private String examId;
    private String title;
    private String subject;
    private long durationMinutes;
    private long totalQuestions;

    public ExamModel() {}

    public String getExamId() { return examId; }
    public void setExamId(String examId) { this.examId = examId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public long getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(long d) { this.durationMinutes = d; } // ← long

    public long getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(long t) { this.totalQuestions = t; }   // ← long
}