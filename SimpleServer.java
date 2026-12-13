import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.*;

public class SimpleServer {
    static final String DB_URL = "jdbc:mariadb://localhost:3306/oakridge_city";
    static final String DB_USER = "oakridge_user";
    static final String DB_PASS = "secure_password";

    public static void main(String[] args) throws Exception {
        Class.forName("org.mariadb.jdbc.Driver");
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);

        // Wrap all handlers with CORS preflight support
        server.createContext("/api/auth/login", withCors(new LoginHandler()));
        server.createContext("/api/submissions", withCors(new SubmissionsHandler()));
        server.createContext("/api/panic", withCors(new PanicHandler()));
        server.createContext("/api/restaurant/feedback", withCors(new FeedbackHandler()));
        server.createContext("/api/health/appointment", withCors(new AppointmentHandler()));
        server.createContext("/api/health/appointments", withCors(new UserAppointmentsHandler()));
        server.createContext("/api/health/upcoming", withCors(new UpcomingAppointmentsHandler()));
        server.createContext("/api/dashboard/stats", withCors(new DashboardStatsHandler()));
        server.createContext("/api/dashboard/safety", withCors(new SafetyHandler()));
        server.createContext("/api/health", withCors(ex -> {
            ex.sendResponseHeaders(200, 0);
            ex.getResponseBody().write("OK".getBytes());
            ex.close();
        }));
        server.setExecutor(null);
        server.start();
        System.out.println("Server running on http://localhost:8081");
    }

    static HttpHandler withCors(HttpHandler h) {
        return ex -> {
            if ("OPTIONS".equals(ex.getRequestMethod())) {
                ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
                ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,Authorization");
                ex.sendResponseHeaders(204, 0);
                ex.getResponseBody().close();
                return;
            }
            h.handle(ex);
        };
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (!"POST".equals(ex.getRequestMethod())) { send(ex, 405, "{}"); return; }

            String body = readBody(ex);
            String username = extractJson(body, "username");
            String password = extractJson(body, "password");

            String json;
            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement(
                     "SELECT id, username, role, password_hash FROM users WHERE username = ? AND is_active = TRUE")) {
                ps.setString(1, username);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && checkPassword(password, rs.getString("password_hash"))) {
                    json = String.format("{\"success\":true,\"token\":\"%s\",\"user\":{\"id\":%d,\"username\":\"%s\",\"role\":\"%s\"}}",
                        UUID.randomUUID(), rs.getInt("id"), rs.getString("username"), rs.getString("role"));
                    send(ex, 200, json);
                } else {
                    send(ex, 401, "{\"success\":false,\"error\":\"Invalid credentials\"}");
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }

        boolean checkPassword(String plain, String hash) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update((plain + "salt").getBytes(StandardCharsets.UTF_8));
                byte[] digest = md.digest();
                StringBuilder sb = new StringBuilder();
                for (byte b : digest) sb.append(String.format("%02x", b));
                return sb.toString().equals(hash);
            } catch (Exception e) { return false; }
        }
    }

    static class SubmissionsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            try (Connection c = getConnection()) {
                if ("POST".equals(method)) {
                    String body = readBody(ex);
                    String source = extractJson(body, "source");
                    String type = extractJson(body, "type");
                    String text = extractJson(body, "text");
                    int userId = getUserIdFromToken(ex);
                    if (userId == -1) { send(ex, 401, "{\"success\":false,\"error\":\"Unauthorized\"}"); return; }

                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO city_submissions (user_id, source, type, text) VALUES (?, ?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, userId);
                        ps.setString(2, source);
                        ps.setString(3, type);
                        ps.setString(4, text);
                        ps.executeUpdate();
                        ResultSet keys = ps.getGeneratedKeys();
                        long id = keys.next() ? keys.getLong(1) : 0;
                        send(ex, 200, "{\"success\":true,\"submissionId\":" + id + "}");
                    }
                } else if ("GET".equals(method)) {
                    int userId = getUserIdFromToken(ex);
                    String role = getUserRoleFromToken(ex);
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

                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        if (!"MAYOR".equals(role) && !"POLICE".equals(role) && !"RESTAURANT".equals(role)) {
                            ps.setInt(1, userId);
                        }
                        ResultSet rs = ps.executeQuery();
                        StringBuilder json = new StringBuilder("{\"success\":true,\"submissions\":[");
                        boolean first = true;
                        while (rs.next()) {
                            if (!first) json.append(",");
                            first = false;
                            json.append(String.format("{\"id\":%d,\"source\":\"%s\",\"type\":\"%s\",\"text\":\"%s\",\"submittedAt\":\"%s\",\"status\":\"%s\",\"username\":\"%s\"}",
                                rs.getLong("id"), escape(rs.getString("source")), escape(rs.getString("type")),
                                escape(rs.getString("text")), rs.getTimestamp("submitted_at"),
                                rs.getString("status"), escape(rs.getString("username"))));
                        }
                        json.append("]}");
                        send(ex, 200, json.toString());
                    }
                } else {
                    send(ex, 405, "{}");
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    static class PanicHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            try (Connection c = getConnection()) {
                if ("POST".equals(ex.getRequestMethod())) {
                    String body = readBody(ex);
                    boolean active = body.contains("\"panicActive\":true");
                    int userId = getUserIdFromToken(ex);
                    String role = getUserRoleFromToken(ex);
                    if (!"MAYOR".equals(role) && !"POLICE".equals(role)) {
                        send(ex, 403, "{\"success\":false,\"error\":\"Forbidden\"}"); return;
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE city_state SET panic_active = ?, updated_at = CURRENT_TIMESTAMP, updated_by = ? WHERE id = 1")) {
                        ps.setBoolean(1, active);
                        ps.setInt(2, userId);
                        ps.executeUpdate();
                        send(ex, 200, "{\"success\":true}");
                    }
                } else if ("GET".equals(ex.getRequestMethod())) {
                    try (PreparedStatement ps = c.prepareStatement("SELECT panic_active, updated_at FROM city_state WHERE id = 1");
                         ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            send(ex, 200, String.format("{\"success\":true,\"panicMode\":{\"panicActive\":%b,\"updatedAt\":\"%s\"}}",
                                rs.getBoolean("panic_active"), rs.getTimestamp("updated_at")));
                        } else {
                            send(ex, 200, "{\"success\":true,\"panicMode\":{\"panicActive\":false}}");
                        }
                    }
                } else {
                    send(ex, 405, "{}");
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    static class FeedbackHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            try (Connection c = getConnection()) {
                if ("POST".equals(ex.getRequestMethod())) {
                    String body = readBody(ex);
                    String restaurantName = extractJson(body, "restaurantName");
                    int rating = extractInt(body, "rating");
                    String reviewText = extractJson(body, "reviewText");
                    boolean isComplaint = body.contains("\"isComplaint\":true");
                    int userId = getUserIdFromToken(ex);
                    if (userId == -1) { send(ex, 401, "{\"success\":false,\"error\":\"Unauthorized\"}"); return; }

                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO restaurant_feedback (user_id, restaurant_name, rating, review_text, is_complaint) VALUES (?, ?, ?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, userId);
                        ps.setString(2, restaurantName);
                        ps.setInt(3, rating);
                        ps.setString(4, reviewText);
                        ps.setBoolean(5, isComplaint);
                        ps.executeUpdate();
                        ResultSet keys = ps.getGeneratedKeys();
                        long id = keys.next() ? keys.getLong(1) : 0;
                        send(ex, 200, "{\"success\":true,\"feedbackId\":" + id + "}");
                    }
                } else if ("GET".equals(ex.getRequestMethod())) {
                    String query = ex.getRequestURI().getQuery();
                    String restaurant = "";
                    if (query != null && query.contains("restaurant=")) {
                        restaurant = java.net.URLDecoder.decode(query.split("restaurant=")[1].split("&")[0], StandardCharsets.UTF_8);
                    }

                    String sql = restaurant.isEmpty()
                        ? "SELECT rf.*, u.username FROM restaurant_feedback rf JOIN users u ON rf.user_id = u.id ORDER BY rf.created_at DESC"
                        : "SELECT rf.*, u.username FROM restaurant_feedback rf JOIN users u ON rf.user_id = u.id WHERE rf.restaurant_name = ? ORDER BY rf.created_at DESC";

                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        if (!restaurant.isEmpty()) ps.setString(1, restaurant);
                        ResultSet rs = ps.executeQuery();
                        StringBuilder json = new StringBuilder("{\"success\":true,\"feedback\":[");
                        boolean first = true;
                        while (rs.next()) {
                            if (!first) json.append(",");
                            first = false;
                            json.append(String.format("{\"id\":%d,\"restaurantName\":\"%s\",\"rating\":%d,\"reviewText\":\"%s\",\"isComplaint\":%b,\"submittedAt\":\"%s\",\"username\":\"%s\"}",
                                rs.getLong("id"), escape(rs.getString("restaurant_name")), rs.getInt("rating"),
                                escape(rs.getString("review_text")), rs.getBoolean("is_complaint"),
                                rs.getTimestamp("created_at"), escape(rs.getString("username"))));
                        }
                        json.append("]}");
                        send(ex, 200, json.toString());
                    }
                } else {
                    send(ex, 405, "{}");
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    static class AppointmentHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (!"POST".equals(ex.getRequestMethod())) { send(ex, 405, "{}"); return; }

            try (Connection c = getConnection()) {
                String body = readBody(ex);
                String appointmentType = extractJson(body, "appointmentType");
                String appointmentDate = extractJson(body, "appointmentDate");
                String notes = extractJson(body, "notes");
                int userId = getUserIdFromToken(ex);
                if (userId == -1) { send(ex, 401, "{\"success\":false,\"error\":\"Unauthorized\"}"); return; }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO health_appointments (user_id, appointment_type, appointment_date, notes) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, appointmentType);
                    ps.setString(3, appointmentDate);
                    ps.setString(4, notes);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    long id = keys.next() ? keys.getLong(1) : 0;
                    send(ex, 200, "{\"success\":true,\"appointmentId\":" + id + "}");
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    static class UserAppointmentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (!"GET".equals(ex.getRequestMethod())) { send(ex, 405, "{}"); return; }

            try (Connection c = getConnection()) {
                int userId = getUserIdFromToken(ex);
                if (userId == -1) { send(ex, 401, "{\"success\":false,\"error\":\"Unauthorized\"}"); return; }

                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT * FROM health_appointments WHERE user_id = ? ORDER BY appointment_date DESC")) {
                    ps.setInt(1, userId);
                    ResultSet rs = ps.executeQuery();
                    StringBuilder json = new StringBuilder("{\"success\":true,\"appointments\":[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format("{\"id\":%d,\"appointmentType\":\"%s\",\"appointmentDate\":\"%s\",\"status\":\"%s\",\"notes\":\"%s\",\"submittedAt\":\"%s\"}",
                            rs.getLong("id"), escape(rs.getString("appointment_type")), rs.getDate("appointment_date"),
                            rs.getString("status"), escape(rs.getString("notes")), rs.getTimestamp("created_at")));
                    }
                    json.append("]}");
                    send(ex, 200, json.toString());
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    static class UpcomingAppointmentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (!"GET".equals(ex.getRequestMethod())) { send(ex, 405, "{}"); return; }

            try (Connection c = getConnection()) {
                String query = ex.getRequestURI().getQuery();
                int limit = 10;
                if (query != null && query.contains("limit=")) {
                    limit = Integer.parseInt(query.split("limit=")[1].split("&")[0]);
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT ha.*, u.username FROM health_appointments ha JOIN users u ON ha.user_id = u.id WHERE ha.appointment_date >= CURDATE() AND ha.status = 'BOOKED' ORDER BY ha.appointment_date ASC LIMIT ?")) {
                    ps.setInt(1, limit);
                    ResultSet rs = ps.executeQuery();
                    StringBuilder json = new StringBuilder("{\"success\":true,\"appointments\":[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format("{\"id\":%d,\"appointmentType\":\"%s\",\"appointmentDate\":\"%s\",\"status\":\"%s\",\"notes\":\"%s\",\"username\":\"%s\"}",
                            rs.getLong("id"), escape(rs.getString("appointment_type")), rs.getDate("appointment_date"),
                            rs.getString("status"), escape(rs.getString("notes")), escape(rs.getString("username"))));
                    }
                    json.append("]}");
                    send(ex, 200, json.toString());
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    static class DashboardStatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (!"GET".equals(ex.getRequestMethod())) { send(ex, 405, "{}"); return; }

            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT * FROM v_dashboard_stats");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String json = String.format("{\"success\":true,\"stats\":{\"totalUsers\":%d,\"pendingComplaints\":%d,\"firCount\":%d,\"briberyCount\":%d,\"foodComplaints\":%d,\"panicActive\":%b,\"totalReviews\":%d,\"upcomingAppointments\":%d}}",
                        rs.getInt("total_users"), rs.getInt("pending_complaints"), rs.getInt("fir_count"),
                        rs.getInt("bribery_count"), rs.getInt("food_complaints"), rs.getBoolean("panic_active"),
                        rs.getInt("total_reviews"), rs.getInt("upcoming_appointments"));
                    send(ex, 200, json);
                } else {
                    send(ex, 200, "{\"success\":true,\"stats\":{}}");
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    static class SafetyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (!"GET".equals(ex.getRequestMethod())) { send(ex, 405, "{}"); return; }

            try (Connection c = getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT * FROM v_safety_index");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int baseScore = rs.getInt("base_score");
                    int panicPenalty = rs.getInt("panic_penalty");
                    int recentIncidents = rs.getInt("recent_incidents");
                    int score = baseScore + panicPenalty - recentIncidents;
                    String status = score >= 80 ? "Secure" : score >= 60 ? "Caution" : "Alert";
                    String json = String.format("{\"success\":true,\"safetyIndex\":{\"safetyScore\":%d,\"status\":\"%s\"}}", score, status);
                    send(ex, 200, json);
                } else {
                    send(ex, 200, "{\"success\":true,\"safetyIndex\":{\"safetyScore\":94,\"status\":\"Secure\"}}");
                }
            } catch (Exception e) {
                send(ex, 500, "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            }
        }
    }

    // --- Utility methods ---
    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    static void send(HttpExchange ex, int code, String json) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,Authorization");
        ex.sendResponseHeaders(code, json.getBytes(StandardCharsets.UTF_8).length);
        ex.getResponseBody().write(json.getBytes(StandardCharsets.UTF_8));
        ex.close();
    }

    static String extractJson(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]*)\"";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(json);
        return m.find() ? m.group(1) : "";
    }

    static int extractInt(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*(\\d+)";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    static int getUserIdFromToken(HttpExchange ex) {
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) return -1;
        // In a real app, validate token. For demo, extract user from DB by token would need a token table.
        // For simplicity, we'll use the first user (or you could parse a JWT). Here we just return 1 for demo.
        // Better: maintain a token->user map in memory.
        return 1; // Demo: assume first user
    }

    static String getUserRoleFromToken(HttpExchange ex) {
        int userId = getUserIdFromToken(ex);
        if (userId == -1) return "CITIZEN";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT role FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("role") : "CITIZEN";
        } catch (Exception e) { return "CITIZEN"; }
    }
}