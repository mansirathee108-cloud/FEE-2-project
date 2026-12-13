package com.oakridge.dao;

import com.oakridge.model.Stats;
import java.sql.*;

public class StatsDao {
    private final DatabasePool pool = DatabasePool.getInstance();

    public StatsDao() {}

    public Stats getDashboardStats() {
        String sql = "SELECT * FROM v_dashboard_stats";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Stats stats = new Stats();
                    stats.setTotalUsers(rs.getInt("total_users"));
                    stats.setPendingComplaints(rs.getInt("pending_complaints"));
                    stats.setFirCount(rs.getInt("fir_count"));
                    stats.setBriberyCount(rs.getInt("bribery_count"));
                    stats.setFoodComplaints(rs.getInt("food_complaints"));
                    stats.setPanicActive(rs.getBoolean("panic_active"));
                    stats.setTotalReviews(rs.getInt("total_reviews"));
                    stats.setUpcomingAppointments(rs.getInt("upcoming_appointments"));
                    return stats;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting dashboard stats", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return new Stats();
    }

    public Stats getSafetyIndex() {
        String sql = "SELECT * FROM v_safety_index";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Stats stats = new Stats();
                    int baseScore = rs.getInt("base_score");
                    int panicPenalty = rs.getInt("panic_penalty");
                    int recentIncidents = rs.getInt("recent_incidents");
                    int score = baseScore + panicPenalty - recentIncidents;
                    stats.setTotalUsers(score); // repurposing field for safety score
                    stats.setPendingComplaints(score >= 80 ? 1 : (score >= 60 ? 2 : 3)); // 1=Secure, 2=Caution, 3=Alert
                    return stats;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting safety index", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        Stats defaultStats = new Stats();
        defaultStats.setTotalUsers(94);
        defaultStats.setPendingComplaints(1);
        return defaultStats;
    }
}