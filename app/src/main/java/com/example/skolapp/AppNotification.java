package com.example.skolapp;

public class AppNotification {
    private String title;
    private String body;
    private String link;       // optional URL e.g. necta results
    private long   timestamp;

    public AppNotification() {}

    public String getTitle()     { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getBody()      { return body; }
    public void setBody(String b) { this.body = b; }
    public String getLink()      { return link; }
    public void setLink(String l) { this.link = l; }
    public long getTimestamp()   { return timestamp; }
    public void setTimestamp(long ts) { this.timestamp = ts; }
}