package com.oakridge.dao;

import com.oakridge.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDao implements Dao<User, Integer> {
    private final DatabasePool pool = DatabasePool.getInstance();

    @Override
    public User findById(Integer id) {
        String sql = "SELECT id, username, password_hash, role, is_active, created_at FROM users WHERE id = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by id", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return null;
    }

    public User findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, role, is_active, created_at FROM users WHERE username = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by username", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return null;
    }

    public User authenticate(String username, String password) {
        String sql = "SELECT id, username, password_hash, role, is_active, created_at FROM users WHERE username = ? AND password_hash = SHA2(CONCAT(?, 'salt'), 256) AND is_active = TRUE";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error authenticating user", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return null;
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, username, password_hash, role, is_active, created_at FROM users";
        List<User> users = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all users", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return users;
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (username, password_hash, role, is_active) VALUES (?, ?, ?, ?)";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getPasswordHash());
                ps.setString(3, user.getRole());
                ps.setBoolean(4, user.isActive());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        user.setId(keys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving user", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return user;
    }

    @Override
    public void update(User user) {
        String sql = "UPDATE users SET username = ?, password_hash = ?, role = ?, is_active = ? WHERE id = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getPasswordHash());
                ps.setString(3, user.getRole());
                ps.setBoolean(4, user.isActive());
                ps.setInt(5, user.getId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating user", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM users WHERE id = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setActive(rs.getBoolean("is_active"));
        u.setCreatedAt(rs.getString("created_at"));
        return u;
    }
}