package com.oakridge.service;

import com.oakridge.dao.RestaurantDao;
import com.oakridge.dao.RestaurantMenuDao;
import com.oakridge.exception.ValidationException;
import com.oakridge.model.Restaurant;
import com.oakridge.model.RestaurantMenu;
import java.util.List;

public class RestaurantService {
    private final RestaurantDao restaurantDao = new RestaurantDao();
    private final RestaurantMenuDao menuDao = new RestaurantMenuDao();

    // Restaurant operations
    public List<Restaurant> getAllActiveRestaurants() {
        return restaurantDao.findAllActive();
    }

    public List<Restaurant> searchRestaurants(String query) {
        if (query == null || query.trim().isEmpty()) {
            return restaurantDao.findAllActive();
        }
        return restaurantDao.findByNameContaining(query.trim());
    }

    public Restaurant getRestaurantById(long id) {
        return restaurantDao.findById(id);
    }

    public Restaurant getRestaurantByName(String name) {
        return restaurantDao.findByName(name);
    }

    public Restaurant createRestaurant(Restaurant restaurant) {
        if (restaurant.getName() == null || restaurant.getName().trim().isEmpty()) {
            throw new ValidationException("Restaurant name is required");
        }
        if (restaurant.getCuisine() == null || restaurant.getCuisine().trim().isEmpty()) {
            throw new ValidationException("Cuisine is required");
        }
        // Check if restaurant already exists
        Restaurant existing = restaurantDao.findByName(restaurant.getName().trim());
        if (existing != null) {
            throw new ValidationException("Restaurant with this name already exists");
        }
        restaurant.setName(restaurant.getName().trim());
        restaurant.setCuisine(restaurant.getCuisine().trim());
        restaurant.setActive(true);
        return restaurantDao.save(restaurant);
    }

    // Menu operations
    public List<RestaurantMenu> getMenuByRestaurantId(long restaurantId) {
        return menuDao.findByRestaurantId(restaurantId);
    }

    public List<RestaurantMenu> getMenuByRestaurantName(String restaurantName) {
        return menuDao.findByRestaurantName(restaurantName);
    }

    public RestaurantMenu createMenuItem(RestaurantMenu menu) {
        if (menu.getRestaurantId() <= 0) {
            throw new ValidationException("Restaurant ID is required");
        }
        if (menu.getItemName() == null || menu.getItemName().trim().isEmpty()) {
            throw new ValidationException("Menu item name is required");
        }
        Restaurant restaurant = restaurantDao.findById(menu.getRestaurantId());
        if (restaurant == null) {
            throw new ValidationException("Restaurant not found");
        }
        menu.setItemName(menu.getItemName().trim());
        if (menu.getCategory() != null) {
            menu.setCategory(menu.getCategory().trim());
        }
        menu.setAvailable(true);
        return menuDao.save(menu);
    }
}