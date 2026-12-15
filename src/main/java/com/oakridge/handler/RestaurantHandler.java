package com.oakridge.handler;

import com.oakridge.model.Restaurant;
import com.oakridge.model.RestaurantMenu;
import com.oakridge.service.RestaurantService;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.*;

public class RestaurantHandler extends BaseHandler {
    private final RestaurantService restaurantService = new RestaurantService();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();

        // /api/restaurants or /api/restaurants/{id} or /api/restaurants/{id}/menu
        if ("GET".equals(method)) {
            if (path.equals("/api/restaurants") || path.equals("/api/restaurants/")) {
                handleGetAll(ex);
            } else if (path.matches("/api/restaurants/\\d+/menu")) {
                handleGetMenuByRestaurantId(ex);
            } else if (path.matches("/api/restaurants/\\d+")) {
                handleGetById(ex);
            } else if (path.matches("/api/restaurants/menu/.*")) {
                handleGetMenuByRestaurantName(ex);
            } else {
                sendError(ex, 404, "Not found");
            }
        } else if ("POST".equals(method)) {
            if (path.equals("/api/restaurants") || path.equals("/api/restaurants/")) {
                handleCreateRestaurant(ex);
            } else if (path.matches("/api/restaurants/\\d+/menu")) {
                handleCreateMenuItem(ex);
            } else {
                sendError(ex, 405, "Method not allowed");
            }
        } else {
            sendError(ex, 405, "Method not allowed");
        }
    }

    private void handleGetAll(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        String search = null;
        if (query != null && query.contains("search=")) {
            search = query.split("search=")[1].split("&")[0];
            search = java.net.URLDecoder.decode(search, java.nio.charset.StandardCharsets.UTF_8);
        }

        List<Restaurant> restaurants = (search != null && !search.isEmpty())
                ? restaurantService.searchRestaurants(search)
                : restaurantService.getAllActiveRestaurants();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Restaurant r : restaurants) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("name", r.getName());
            map.put("cuisine", r.getCuisine());
            map.put("address", r.getAddress());
            map.put("phone", r.getPhone());
            map.put("isActive", r.isActive());
            map.put("createdAt", r.getCreatedAt());
            result.add(map);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("restaurants", result);
        sendResponse(ex, 200, response);
    }

    private void handleGetById(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String idStr = path.replace("/api/restaurants/", "");
        try {
            long id = Long.parseLong(idStr);
            Restaurant restaurant = restaurantService.getRestaurantById(id);
            if (restaurant == null) {
                sendError(ex, 404, "Restaurant not found");
                return;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("id", restaurant.getId());
            map.put("name", restaurant.getName());
            map.put("cuisine", restaurant.getCuisine());
            map.put("address", restaurant.getAddress());
            map.put("phone", restaurant.getPhone());
            map.put("isActive", restaurant.isActive());
            map.put("createdAt", restaurant.getCreatedAt());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("restaurant", map);
            sendResponse(ex, 200, response);
        } catch (NumberFormatException e) {
            sendError(ex, 400, "Invalid restaurant ID");
        }
    }

    private void handleGetMenuByRestaurantId(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String idStr = path.replace("/api/restaurants/", "").replace("/menu", "");
        try {
            long id = Long.parseLong(idStr);
            Restaurant restaurant = restaurantService.getRestaurantById(id);
            if (restaurant == null) {
                sendError(ex, 404, "Restaurant not found");
                return;
            }
            List<RestaurantMenu> menus = restaurantService.getMenuByRestaurantId(id);
            List<Map<String, Object>> result = new ArrayList<>();
            for (RestaurantMenu m : menus) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", m.getId());
                map.put("restaurantId", m.getRestaurantId());
                map.put("itemName", m.getItemName());
                map.put("price", m.getPrice());
                map.put("category", m.getCategory());
                map.put("isAvailable", m.isAvailable());
                map.put("createdAt", m.getCreatedAt());
                result.add(map);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("menu", result);
            sendResponse(ex, 200, response);
        } catch (NumberFormatException e) {
            sendError(ex, 400, "Invalid restaurant ID");
        }
    }

    private void handleGetMenuByRestaurantName(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String name = path.replace("/api/restaurants/menu/", "");
        name = java.net.URLDecoder.decode(name, java.nio.charset.StandardCharsets.UTF_8);

        List<RestaurantMenu> menus = restaurantService.getMenuByRestaurantName(name);
        List<Map<String, Object>> result = new ArrayList<>();
        for (RestaurantMenu m : menus) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("restaurantId", m.getRestaurantId());
            map.put("itemName", m.getItemName());
            map.put("price", m.getPrice());
            map.put("category", m.getCategory());
            map.put("isAvailable", m.isAvailable());
            map.put("createdAt", m.getCreatedAt());
            result.add(map);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("menu", result);
        sendResponse(ex, 200, response);
    }

    private void handleCreateRestaurant(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        // Check if user is admin/mayor
        if (!isAdmin(userId)) {
            sendError(ex, 403, "Only administrators can create restaurants");
            return;
        }

        CreateRestaurantRequest req = parseBody(ex, CreateRestaurantRequest.class);
        Restaurant restaurant = new Restaurant();
        restaurant.setName(req.name);
        restaurant.setCuisine(req.cuisine);
        restaurant.setAddress(req.address);
        restaurant.setPhone(req.phone);

        Restaurant saved = restaurantService.createRestaurant(restaurant);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("restaurantId", saved.getId());
        sendResponse(ex, 200, response);
    }

    private void handleCreateMenuItem(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        if (!isAdmin(userId)) {
            sendError(ex, 403, "Only administrators can create menu items");
            return;
        }

        String path = ex.getRequestURI().getPath();
        String idStr = path.replace("/api/restaurants/", "").replace("/menu", "");
        try {
            long restaurantId = Long.parseLong(idStr);
            CreateMenuItemRequest req = parseBody(ex, CreateMenuItemRequest.class);
            RestaurantMenu menu = new RestaurantMenu();
            menu.setRestaurantId(restaurantId);
            menu.setItemName(req.itemName);
            menu.setPrice(req.price);
            menu.setCategory(req.category);

            RestaurantMenu saved = restaurantService.createMenuItem(menu);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("menuId", saved.getId());
            sendResponse(ex, 200, response);
        } catch (NumberFormatException e) {
            sendError(ex, 400, "Invalid restaurant ID");
        }
    }

    private boolean isAdmin(int userId) {
        // Simple check - in real app, use UserDao to check role
        return userId == 1; // mayor has id 1
    }

    public static class CreateRestaurantRequest {
        public String name;
        public String cuisine;
        public String address;
        public String phone;
    }

    public static class CreateMenuItemRequest {
        public String itemName;
        public java.math.BigDecimal price;
        public String category;
    }
}