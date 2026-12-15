package com.oakridge.model;

public class Restaurant {
    private long id;
    private String name;
    private String cuisine;
    private String address;
    private String phone;
    private boolean active;
    private String createdAt;

    public Restaurant() {}

    public Restaurant(long id, String name, String cuisine, String address, String phone, boolean active, String createdAt) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.address = address;
        this.phone = phone;
        this.active = active;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}