package com.oakridge.dao;

import com.oakridge.model.PanicState;
import java.sql.*;

public class PanicDao {
    private final DatabasePool pool = DatabasePool.getInstance();

    public PanicDao() {}

    public PanicState getPanicState() {
        String sql = "SELECT panic_active, updated_at, updated_by FROM city_state WHERE id = 1";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PanicState psState = new PanicState();
                    psState.setPanicActive(rs.getBoolean("panic_active"));
                    psState.setUpdatedAt(rs.getString("updated_at"));
                    psState.setUpdatedBy(rs.getInt("updated_by"));
                    return psState;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting panic state", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        PanicState defaultState = new PanicState();
        defaultState.setPanicActive(false);
        return defaultState;
    }

    public void setPanicState(boolean active, int updatedBy) {
        String sql = "UPDATE city_state SET panic_active = ?, updated_at = CURRENT_TIMESTAMP, updated_by = ? WHERE id = 1";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setBoolean(1, active);
                ps.setInt(2, updatedBy);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error setting panic state", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
    }
}