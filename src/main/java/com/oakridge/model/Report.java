package com.oakridge.model;

import java.util.Objects;

public abstract class Report implements Comparable<Report>, Auditable {
    private long id;
    private int userId;
    private String submittedAt;
    private String text;

    public Report() {}

    public Report(long id, int userId, String submittedAt, String text) {
        this.id = id;
        this.userId = userId;
        this.submittedAt = submittedAt;
        this.text = text;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public abstract String getType();

    @Override
    public int compareTo(Report other) {
        return this.submittedAt.compareTo(other.submittedAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Report report = (Report) o;
        return id == report.id &&
               userId == report.userId &&
               Objects.equals(submittedAt, report.submittedAt) &&
               Objects.equals(text, report.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, submittedAt, text);
    }

    @Override
    public String toString() {
        return getType() + "{id=" + id + ", userId=" + userId + ", submittedAt='" + submittedAt + "', text='" + text + "'}";
    }

    public static Report fromSubmission(Submission s) {
        if (s == null) return null;
        String source = s.getSource();
        if ("FIR Report".equals(source)) {
            return new FirReport(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText(), "");
        } else if ("Anti-Bribery Report".equals(source)) {
            return new BriberyReport(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText(), 0.0);
        } else if ("Food Complaint".equals(source)) {
            return new FoodReport(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText(), "");
        }
        return new Report(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText()) {
            @Override public String getType() { return "Generic Report"; }
        };
    }

    @Override
    public String getAuditAction() {
        return "REPORT_GENERATED";
    }

    @Override
    public String getAuditDetails() {
        return "Report ID: " + id + ", Type: " + getType() + ", User: " + userId;
    }
}