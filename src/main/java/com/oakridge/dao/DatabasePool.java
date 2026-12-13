package com.oakridge.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DatabasePool {
    private static final String DB_URL = "jdbc:mariadb://localhost:3306/oakridge_city";
    private static final String DB_USER = "oakridge_user";
    private static final String DB_PASS = "secure_password";
    private static final int MAX_CONNECTIONS = 10;

    private final List<Connection> availableConnections = new ArrayList<>();
    private final List<Connection> usedConnections = new ArrayList<>();
    private boolean shutdown = false;

    private static class Holder {
        static final DatabasePool INSTANCE = new DatabasePool();
    }

    public static DatabasePool getInstance() {
        return Holder.INSTANCE;
    }

    private DatabasePool() {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            for (int i = 0; i < MAX_CONNECTIONS; i++) {
                availableConnections.add(createConnection());
            }
            Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database pool", e);
        }
    }

    private Connection createConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public synchronized Connection getConnection() throws SQLException {
        if (shutdown) {
            throw new SQLException("Database pool is shut down");
        }
        if (availableConnections.isEmpty()) {
            if (usedConnections.size() < MAX_CONNECTIONS) {
                return createConnection();
            }
            throw new SQLException("Connection pool exhausted");
        }
        Connection conn = availableConnections.remove(availableConnections.size() - 1);
        usedConnections.add(conn);
        return conn;
    }

    public synchronized void releaseConnection(Connection conn) {
        if (conn == null) return;
        usedConnections.remove(conn);
        if (!shutdown && availableConnections.size() < MAX_CONNECTIONS) {
            availableConnections.add(conn);
        } else {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    public synchronized void shutdown() {
        shutdown = true;
        for (Connection conn : availableConnections) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        for (Connection conn : usedConnections) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        availableConnections.clear();
        usedConnections.clear();
    }
}