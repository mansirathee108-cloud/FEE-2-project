package com.oakridge.model;

public class FoodReport extends Report {
    private String restaurantName;

    public FoodReport() {
        super();
    }

    public FoodReport(long id, int userId, String submittedAt, String text, String restaurantName) {
        super(id, userId, submittedAt, text);
        this.restaurantName = restaurantName;
    }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    @Override
    public String getType() {
        return "Food Complaint";
    }

    @Override
    public String toString() {
        return "FoodReport{restaurantName='" + restaurantName + "', " + super.toString() + "}";
    }
}