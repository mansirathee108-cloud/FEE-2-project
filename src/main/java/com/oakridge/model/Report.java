package com.oakridge.model;

public abstract class Report {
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

    public static Report fromSubmission(Submission s) {
        if (s == null) return null;
        String source = s.getSource();
        if ("FIR Report".equals(source)) {
            return new FirReport(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText());
        } else if ("Anti-Bribery Report".equals(source)) {
            return new BriberyReport(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText());
        } else if ("Food Complaint".equals(source)) {
            return new FoodReport(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText());
        }
        return new Report(s.getId(), s.getUserId(), s.getSubmittedAt(), s.getText()) {
            @Override public String getType() { return "Generic Report"; }
        };
    }
}