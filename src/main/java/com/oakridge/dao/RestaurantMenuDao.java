package com.oakridge.dao;

import com.oakridge.model.RestaurantMenu;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantMenuDao implements Dao<RestaurantMenu, Long> {
    private final DatabasePool pool = DatabasePool.getInstance();

    public List<RestaurantMenu> findByRestaurantId(long restaurantId) {
        String sql = "SELECT * FROM restaurant_menus WHERE restaurant_id = ? AND is_available = TRUE ORDER BY category, item_name";
        List<RestaurantMenu> menus = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, restaurantId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        menus.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding menu by restaurant id", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return menus;
    }

    public List<RestaurantMenu> findByRestaurantName(String restaurantName) {
        String sql = "SELECT rm.* FROM restaurant_menus rm JOIN restaurants r ON rm.restaurant_id = r.id WHERE r.name = ? AND rm.is_available = TRUE ORDER BY rm.category, rm.item_name";
        List<RestaurantMenu> menus = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, restaurantName);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        menus.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding menu by restaurant name", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return menus;
    }

    @Override
    public List<RestaurantMenu> findAll() {
        String sql = "SELECT * FROM restaurant_menus WHERE is_available = TRUE ORDER BY restaurant_id, category, item_name";
        List<RestaurantMenu> menus = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    menus.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all menus", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return menus;
    }

    @Override
    public RestaurantMenu save(RestaurantMenu menu) {
        String sql = "INSERT INTO restaurant_menus (restaurant_id, item_name, price, category, is_available) VALUES (?, ?, ?, ?, ?)";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, menu.getRestaurantId());
                ps.setString(2, menu.getItemName());
                ps.setBigDecimal(3, menu.getPrice());
                ps.setString(4, menu.getCategory());
                ps.setBoolean(5, menu.isAvailable());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        menu.setId(keys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving menu item", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return menu;
    }

    private RestaurantMenu mapRow(ResultSet rs) throws SQLException {
        RestaurantMenu m = new RestaurantMenu();
        m.setId(rs.getLong("id"));
        m.setRestaurantId(rs.getLong("restaurant_id"));
        m.setItemName(rs.getString("item_name"));
        m.setPrice(rs.getBigDecimal("price"));
        m.setCategory(rs.getString("category"));
        m.setAvailable(rs.getBoolean("is_available"));
        m.setCreatedAt(rs.getString("created_at"));
        return m;
    }
}