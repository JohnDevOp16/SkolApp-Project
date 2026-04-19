package com.example.skolapp;

public class ChatMessage {
    private String messageId;
    private String senderId;
    private String senderEmail;
    private String message;
    private long   timestamp;

    public ChatMessage() {} // required for Firebase

    public ChatMessage(String senderId, String senderEmail,
                       String message, long timestamp) {
        this.senderId    = senderId;
        this.senderEmail = senderEmail;
        this.message     = message;
        this.timestamp   = timestamp;
    }

    public String getMessageId()   { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    public String getSenderId()    { return senderId; }
    public void setSenderId(String s) { this.senderId = s; }
    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String s) { this.senderEmail = s; }
    public String getMessage()     { return message; }
    public void setMessage(String m) { this.message = m; }
    public long getTimestamp()     { return timestamp; }
    public void setTimestamp(long t) { this.timestamp = t; }
}