package com.oakridge.model;

public class Stats {
    private int totalUsers;
    private int pendingComplaints;
    private int firCount;
    private int briberyCount;
    private int foodComplaints;
    private boolean panicActive;
    private int totalReviews;
    private int upcomingAppointments;

    public Stats() {}

    public Stats(int totalUsers, int pendingComplaints, int firCount, int briberyCount, int foodComplaints, boolean panicActive, int totalReviews, int upcomingAppointments) {
        this.totalUsers = totalUsers;
        this.pendingComplaints = pendingComplaints;
        this.firCount = firCount;
        this.briberyCount = briberyCount;
        this.foodComplaints = foodComplaints;
        this.panicActive = panicActive;
        this.totalReviews = totalReviews;
        this.upcomingAppointments = upcomingAppointments;
    }

    public int getTotalUsers() { return totalUsers; }
    public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }

    public int getPendingComplaints() { return pendingComplaints; }
    public void setPendingComplaints(int pendingComplaints) { this.pendingComplaints = pendingComplaints; }

    public int getFirCount() { return firCount; }
    public void setFirCount(int firCount) { this.firCount = firCount; }

    public int getBriberyCount() { return briberyCount; }
    public void setBriberyCount(int briberyCount) { this.briberyCount = briberyCount; }

    public int getFoodComplaints() { return foodComplaints; }
    public void setFoodComplaints(int foodComplaints) { this.foodComplaints = foodComplaints; }

    public boolean isPanicActive() { return panicActive; }
    public void setPanicActive(boolean panicActive) { this.panicActive = panicActive; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public int getUpcomingAppointments() { return upcomingAppointments; }
    public void setUpcomingAppointments(int upcomingAppointments) { this.upcomingAppointments = upcomingAppointments; }

}