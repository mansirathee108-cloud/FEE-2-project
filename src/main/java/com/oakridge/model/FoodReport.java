package com.oakridge.model;

public class FoodReport extends Report {
    public FoodReport() {
        super();
    }

    public FoodReport(long id, int userId, String submittedAt, String text) {
        super(id, userId, submittedAt, text);
    }

    @Override
    public String getType() {
        return "Food Complaint";
    }
}