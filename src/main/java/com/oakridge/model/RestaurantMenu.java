package com.oakridge.model;

import java.math.BigDecimal;

public class RestaurantMenu {
    private long id;
    private long restaurantId;
    private String itemName;
    private BigDecimal price;
    private String category;
    private boolean available;
    private String createdAt;

    public RestaurantMenu() {}

    public RestaurantMenu(long id, long restaurantId, String itemName, BigDecimal price, String category, boolean available, String createdAt) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.itemName = itemName;
        this.price = price;
        this.category = category;
        this.available = available;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(long restaurantId) { this.restaurantId = restaurantId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}