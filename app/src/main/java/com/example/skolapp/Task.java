package com.example.skolapp;

public class Task {
    public String name;
    public String fileUrl;

    // Required empty constructor for Firebase DataSnapshot.getValue(Task.class)
    public Task() {}

    public Task(String name, String fileUrl) {
        this.name = name;
        this.fileUrl = fileUrl;
    }
}