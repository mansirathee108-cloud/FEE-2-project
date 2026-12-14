package com.oakridge.model;

public class BriberyReport extends Report {
    public BriberyReport() {
        super();
    }

    public BriberyReport(long id, int userId, String submittedAt, String text) {
        super(id, userId, submittedAt, text);
    }

    @Override
    public String getType() {
        return "Bribery Report";
    }
}