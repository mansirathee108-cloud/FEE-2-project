package com.oakridge.model;

public class BriberyReport extends Report {
    private double amount;

    public BriberyReport() {
        super();
    }

    public BriberyReport(long id, int userId, String submittedAt, String text, double amount) {
        super(id, userId, submittedAt, text);
        this.amount = amount;
    }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    @Override
    public String getType() {
        return "Bribery Report";
    }

    @Override
    public String toString() {
        return "BriberyReport{amount=" + amount + ", " + super.toString() + "}";
    }
}