package com.oakridge.model;

public class Feedback {
    private long id;
    private int userId;
    private String restaurantName;
    private int rating;
    private String reviewText;
    private boolean isComplaint;
    private String createdAt;
    private String username;

    public Feedback() {}

    public Feedback(long id, int userId, String restaurantName, int rating, String reviewText, boolean isComplaint, String createdAt, String username) {
        this.id = id;
        this.userId = userId;
        this.restaurantName = restaurantName;
        this.rating = rating;
        this.reviewText = reviewText;
        this.isComplaint = isComplaint;
        this.createdAt = createdAt;
        this.username = username;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    public boolean isComplaint() { return isComplaint; }
    public void setComplaint(boolean complaint) { isComplaint = complaint; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

}