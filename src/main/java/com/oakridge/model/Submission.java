package com.oakridge.model;

public class Submission {
    private long id;
    private int userId;
    private String source;
    private String type;
    private String text;
    private String status;
    private String submittedAt;
    private String username;

    public Submission() {}

    public Submission(long id, int userId, String source, String type, String text, String status, String submittedAt, String username) {
        this.id = id;
        this.userId = userId;
        this.source = source;
        this.type = type;
        this.text = text;
        this.status = status;
        this.submittedAt = submittedAt;
        this.username = username;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

}