package com.oakridge.dao;

import com.oakridge.model.Feedback;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDao implements Dao<Feedback, Long> {
    private final DatabasePool pool = DatabasePool.getInstance();

    public List<Feedback> findByRestaurant(String restaurantName) {
        String sql = "SELECT rf.*, u.username FROM restaurant_feedback rf JOIN users u ON rf.user_id = u.id WHERE rf.restaurant_name = ? ORDER BY rf.created_at DESC";
        List<Feedback> feedback = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, restaurantName);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        feedback.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding feedback by restaurant", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return feedback;
    }

    @Override
    public List<Feedback> findAll() {
        String sql = "SELECT rf.*, u.username FROM restaurant_feedback rf JOIN users u ON rf.user_id = u.id ORDER BY rf.created_at DESC";
        List<Feedback> feedback = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    feedback.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all feedback", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return feedback;
    }

    @Override
    public Feedback save(Feedback feedback) {
        String sql = "INSERT INTO restaurant_feedback (user_id, restaurant_name, rating, review_text, is_complaint) VALUES (?, ?, ?, ?, ?)";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, feedback.getUserId());
                ps.setString(2, feedback.getRestaurantName());
                ps.setInt(3, feedback.getRating());
                ps.setString(4, feedback.getReviewText());
                ps.setBoolean(5, feedback.isComplaint());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        feedback.setId(keys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving feedback", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return feedback;
    }

    private Feedback mapRow(ResultSet rs) throws SQLException {
        Feedback f = new Feedback();
        f.setId(rs.getLong("id"));
        f.setUserId(rs.getInt("user_id"));
        f.setRestaurantName(rs.getString("restaurant_name"));
        f.setRating(rs.getInt("rating"));
        f.setReviewText(rs.getString("review_text"));
        f.setComplaint(rs.getBoolean("is_complaint"));
        f.setCreatedAt(rs.getString("created_at"));
        f.setUsername(rs.getString("username"));
        return f;
    }
}