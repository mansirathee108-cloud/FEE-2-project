package com.oakridge.model;

import java.util.Objects;

public class Submission implements Auditable {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Submission that = (Submission) o;
        return id == that.id &&
               userId == that.userId &&
               Objects.equals(source, that.source) &&
               Objects.equals(type, that.type) &&
               Objects.equals(text, that.text) &&
               Objects.equals(status, that.status) &&
               Objects.equals(submittedAt, that.submittedAt) &&
               Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, source, type, text, status, submittedAt, username);
    }

    @Override
    public String toString() {
        return "Submission{id=" + id + ", userId=" + userId + ", source='" + source + "', type='" + type + "', text='" + text + "', status='" + status + "', submittedAt='" + submittedAt + "', username='" + username + "'}";
    }

    @Override
    public String getAuditAction() {
        return "SUBMISSION_CREATED";
    }

    @Override
    public String getAuditDetails() {
        return "Submission ID: " + id + ", Source: " + source + ", Type: " + type;
    }
}