package com.example.skolapp;

import java.util.HashMap;
import java.util.Map;

public class Userprogress {
    public String userId;
    public int totalXP;
    // subject name → list of scores e.g. {"Chemistry": [94, 88, 91]}
    public Map<String, Object> subjectScores;

    public Userprogress() {}

    public Userprogress(String userId) {
        this.userId        = userId;
        this.totalXP       = 0;
        this.subjectScores = new HashMap<>();
    }
}