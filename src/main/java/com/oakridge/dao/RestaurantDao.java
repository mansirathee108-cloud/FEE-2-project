package com.oakridge.dao;

import com.oakridge.model.Restaurant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantDao implements Dao<Restaurant, Long> {
    private final DatabasePool pool = DatabasePool.getInstance();

    public List<Restaurant> findAllActive() {
        String sql = "SELECT * FROM restaurants WHERE is_active = TRUE ORDER BY name ASC";
        List<Restaurant> restaurants = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    restaurants.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding active restaurants", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return restaurants;
    }

    public List<Restaurant> findByNameContaining(String query) {
        String sql = "SELECT * FROM restaurants WHERE is_active = TRUE AND (name LIKE ? OR cuisine LIKE ?) ORDER BY name ASC";
        List<Restaurant> restaurants = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                String searchTerm = "%" + query + "%";
                ps.setString(1, searchTerm);
                ps.setString(2, searchTerm);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        restaurants.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error searching restaurants", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return restaurants;
    }

    public Restaurant findById(long id) {
        String sql = "SELECT * FROM restaurants WHERE id = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding restaurant by id", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return null;
    }

    public Restaurant findByName(String name) {
        String sql = "SELECT * FROM restaurants WHERE name = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, name);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding restaurant by name", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return null;
    }

    @Override
    public List<Restaurant> findAll() {
        String sql = "SELECT * FROM restaurants ORDER BY name ASC";
        List<Restaurant> restaurants = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    restaurants.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all restaurants", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return restaurants;
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        String sql = "INSERT INTO restaurants (name, cuisine, address, phone, is_active) VALUES (?, ?, ?, ?, ?)";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, restaurant.getName());
                ps.setString(2, restaurant.getCuisine());
                ps.setString(3, restaurant.getAddress());
                ps.setString(4, restaurant.getPhone());
                ps.setBoolean(5, restaurant.isActive());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        restaurant.setId(keys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving restaurant", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return restaurant;
    }

    public Restaurant update(Restaurant restaurant) {
        String sql = "UPDATE restaurants SET name = ?, cuisine = ?, address = ?, phone = ?, is_active = ? WHERE id = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, restaurant.getName());
                ps.setString(2, restaurant.getCuisine());
                ps.setString(3, restaurant.getAddress());
                ps.setString(4, restaurant.getPhone());
                ps.setBoolean(5, restaurant.isActive());
                ps.setLong(6, restaurant.getId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating restaurant", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return restaurant;
    }

    private Restaurant mapRow(ResultSet rs) throws SQLException {
        Restaurant r = new Restaurant();
        r.setId(rs.getLong("id"));
        r.setName(rs.getString("name"));
        r.setCuisine(rs.getString("cuisine"));
        r.setAddress(rs.getString("address"));
        r.setPhone(rs.getString("phone"));
        r.setActive(rs.getBoolean("is_active"));
        r.setCreatedAt(rs.getString("created_at"));
        return r;
    }
}