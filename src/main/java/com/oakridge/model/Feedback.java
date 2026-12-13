package com.oakridge.model;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Feedback that = (Feedback) o;
        return id == that.id &&
               userId == that.userId &&
               rating == that.rating &&
               isComplaint == that.isComplaint &&
               Objects.equals(restaurantName, that.restaurantName) &&
               Objects.equals(reviewText, that.reviewText) &&
               Objects.equals(createdAt, that.createdAt) &&
               Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, restaurantName, rating, reviewText, isComplaint, createdAt, username);
    }

    @Override
    public String toString() {
        return "Feedback{id=" + id + ", userId=" + userId + ", restaurantName='" + restaurantName + "', rating=" + rating + ", reviewText='" + reviewText + "', isComplaint=" + isComplaint + ", createdAt='" + createdAt + "', username='" + username + "'}";
    }
}