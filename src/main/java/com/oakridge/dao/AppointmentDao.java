package com.oakridge.dao;

import com.oakridge.model.Appointment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDao implements Dao<Appointment, Long> {
    private final DatabasePool pool = DatabasePool.getInstance();

    public List<Appointment> findByUserId(int userId) {
        String sql = "SELECT ha.*, u.username FROM health_appointments ha JOIN users u ON ha.user_id = u.id WHERE ha.user_id = ? ORDER BY ha.appointment_date DESC";
        List<Appointment> appointments = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        appointments.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding appointments by user", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return appointments;
    }

    public List<Appointment> findUpcoming(int limit) {
        String sql = "SELECT ha.*, u.username FROM health_appointments ha JOIN users u ON ha.user_id = u.id WHERE ha.appointment_date >= CURDATE() AND ha.status = 'BOOKED' ORDER BY ha.appointment_date ASC LIMIT ?";
        List<Appointment> appointments = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        appointments.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding upcoming appointments", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return appointments;
    }

    @Override
    public List<Appointment> findAll() {
        String sql = "SELECT ha.*, u.username FROM health_appointments ha JOIN users u ON ha.user_id = u.id ORDER BY ha.appointment_date DESC";
        List<Appointment> appointments = new ArrayList<>();
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all appointments", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return appointments;
    }

    @Override
    public Appointment save(Appointment appointment) {
        String sql = "INSERT INTO health_appointments (user_id, appointment_type, appointment_date, notes) VALUES (?, ?, ?, ?)";
        Connection c = null;
        try {
            c = pool.getConnection();
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, appointment.getUserId());
                ps.setString(2, appointment.getAppointmentType());
                ps.setString(3, appointment.getAppointmentDate());
                ps.setString(4, appointment.getNotes());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        appointment.setId(keys.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving appointment", e);
        } finally {
            if (c != null) pool.releaseConnection(c);
        }
        return appointment;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getLong("id"));
        a.setUserId(rs.getInt("user_id"));
        a.setAppointmentType(rs.getString("appointment_type"));
        a.setAppointmentDate(rs.getString("appointment_date"));
        a.setStatus(rs.getString("status"));
        a.setNotes(rs.getString("notes"));
        a.setCreatedAt(rs.getString("created_at"));
        a.setUsername(rs.getString("username"));
        return a;
    }
}