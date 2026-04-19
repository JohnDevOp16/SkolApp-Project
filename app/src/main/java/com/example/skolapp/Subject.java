package com.example.skolapp;

public class Subject {
    private String name;
    private String icon;
    private int questionCount;

    public Subject(String name, String icon, int questionCount) {
        this.name          = name;
        this.icon          = icon;
        this.questionCount = questionCount;
    }

    public String getName()        { return name; }
    public String getIcon()        { return icon; }
    public int getQuestionCount()  { return questionCount; }
}