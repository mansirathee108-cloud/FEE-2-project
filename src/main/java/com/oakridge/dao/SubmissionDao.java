package com.oakridge.dao;

import com.oakridge.model.Submission;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubmissionDao implements Dao<Submission, Long> {
    private final DatabasePool pool = DatabasePool.getInstance();

    @Override
    public Submission findById(Long id) {
        String sql = "SELECT cs.*, u.username FROM city_submissions cs JOIN users u ON cs.user_id = u.id WHERE cs.id = ?";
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
            throw new RuntimeException("Error finding submission by id", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return null;
    }

    public List<Submission> findByRoleAndUserId(String role, int userId) {
        String sql;
        if ("MAYOR".equals(role)) {
            sql = "SELECT cs.*, u.username FROM city_submissions cs JOIN users u ON cs.user_id = u.id ORDER BY cs.submitted_at DESC";
        } else if ("POLICE".equals(role)) {
            sql = "SELECT cs.*, u.username FROM city_submissions cs JOIN users u ON cs.user_id = u.id WHERE cs.source IN ('FIR Report','Anti-Bribery Report','Security') ORDER BY cs.submitted_at DESC";
        } else if ("RESTAURANT".equals(role)) {
            sql = "SELECT cs.*, u.username FROM city_submissions cs JOIN users u ON cs.user_id = u.id WHERE cs.source = 'Food Complaint' ORDER BY cs.submitted_at DESC";
        } else {
            sql = "SELECT cs.*, u.username FROM city_submissions cs JOIN users u ON cs.user_id = u.id WHERE cs.user_id = ? ORDER BY cs.submitted_at DESC";
        }

        List<Submission> submissions = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                if (!"MAYOR".equals(role) && !"POLICE".equals(role) && !"RESTAURANT".equals(role)) {
                    ps.setInt(1, userId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        submissions.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding submissions by role", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return submissions;
    }

    @Override
    public List<Submission> findAll() {
        String sql = "SELECT cs.*, u.username FROM city_submissions cs JOIN users u ON cs.user_id = u.id ORDER BY cs.submitted_at DESC";
        List<Submission> submissions = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    submissions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all submissions", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return submissions;
    }

    @Override
    public Submission save(Submission submission) {
        String sql = "INSERT INTO city_submissions (user_id, source, type, text) VALUES (?, ?, ?, ?)";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, submission.getUserId());
                ps.setString(2, submission.getSource());
                ps.setString(3, submission.getType());
                ps.setString(4, submission.getText());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        submission.setId(keys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving submission", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return submission;
    }

    @Override
    public void update(Submission submission) {
        String sql = "UPDATE city_submissions SET status = ? WHERE id = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, submission.getStatus());
                ps.setLong(2, submission.getId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error updating submission", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM city_submissions WHERE id = ?";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting submission", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
    }

    private Submission mapRow(ResultSet rs) throws SQLException {
        Submission s = new Submission();
        s.setId(rs.getLong("id"));
        s.setUserId(rs.getInt("user_id"));
        s.setSource(rs.getString("source"));
        s.setType(rs.getString("type"));
        s.setText(rs.getString("text"));
        s.setStatus(rs.getString("status"));
        s.setSubmittedAt(rs.getString("submitted_at"));
        s.setUsername(rs.getString("username"));
        return s;
    }
}