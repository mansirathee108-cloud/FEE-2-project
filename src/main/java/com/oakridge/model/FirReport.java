package com.oakridge.model;

public class FirReport extends Report {
    public FirReport() {
        super();
    }

    public FirReport(long id, int userId, String submittedAt, String text) {
        super(id, userId, submittedAt, text);
    }

    @Override
    public String getType() {
        return "FIR Report";
    }
}