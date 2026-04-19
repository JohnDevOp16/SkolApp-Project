package com.example.skolapp;

public class Quiz {

    private String subject;
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer;

    // These are NOT stored in Firebase — only used at runtime
    private transient boolean submitted = false;
    private transient String  userAnswer = "";

    // Required empty constructor for Firebase
    public Quiz() {}

    public Quiz(String subject,String question, String optionA, String optionB,
                String optionC, String optionD, String correctAnswer) {
        this.subject       = subject;
        this.question      = question;
        this.optionA       = optionA;
        this.optionB       = optionB;
        this.optionC       = optionC;
        this.optionD       = optionD;
        this.correctAnswer = correctAnswer;
    }

    // Getters
    public String getSubject()      { return subject; }
    public String getQuestion()      { return question; }
    public String getOptionA()       { return optionA; }
    public String getOptionB()       { return optionB; }
    public String getOptionC()       { return optionC; }
    public String getOptionD()       { return optionD; }
    public String getCorrectAnswer() { return correctAnswer; }
    public boolean isSubmitted()     { return submitted; }
    public String getUserAnswer()    { return userAnswer; }

    // Setters

    public void setSubject(String subject)            { this.subject = subject; }
    public void setQuestion(String question)           { this.question = question; }
    public void setOptionA(String optionA)             { this.optionA = optionA; }
    public void setOptionB(String optionB)             { this.optionB = optionB; }
    public void setOptionC(String optionC)             { this.optionC = optionC; }
    public void setOptionD(String optionD)             { this.optionD = optionD; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public void setSubmitted(boolean submitted)        { this.submitted = submitted; }
    public void setUserAnswer(String userAnswer)       { this.userAnswer = userAnswer; }
}