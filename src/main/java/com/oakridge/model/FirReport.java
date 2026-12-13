package com.oakridge.model;

public class FirReport extends Report {
    private String crimeType;

    public FirReport() {
        super();
    }

    public FirReport(long id, int userId, String submittedAt, String text, String crimeType) {
        super(id, userId, submittedAt, text);
        this.crimeType = crimeType;
    }

    public String getCrimeType() { return crimeType; }
    public void setCrimeType(String crimeType) { this.crimeType = crimeType; }

    @Override
    public String getType() {
        return "FIR Report";
    }

    @Override
    public String toString() {
        return "FirReport{crimeType='" + crimeType + "', " + super.toString() + "}";
    }
}