package com.oakridge.handler;

import com.oakridge.model.Stats;
import com.oakridge.service.StatsService;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.*;

public class StatsHandler extends BaseHandler {
    private final StatsService statsService = new StatsService();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        if (!"GET".equals(ex.getRequestMethod())) {
            sendError(ex, 405, "Method not allowed");
            return;
        }
        String path = ex.getRequestURI().getPath();
        if (path.endsWith("/stats")) {
            handleGetStats(ex);
        } else if (path.endsWith("/safety")) {
            handleGetSafety(ex);
        } else {
            sendError(ex, 405, "Method not allowed");
        }
    }

    private void handleGetStats(HttpExchange ex) throws IOException {
        Stats stats = statsService.getDashboardStats();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        Map<String, Object> statsMap = new HashMap<>();
        statsMap.put("totalUsers", stats.getTotalUsers());
        statsMap.put("pendingComplaints", stats.getPendingComplaints());
        statsMap.put("firCount", stats.getFirCount());
        statsMap.put("briberyCount", stats.getBriberyCount());
        statsMap.put("foodComplaints", stats.getFoodComplaints());
        statsMap.put("panicActive", stats.isPanicActive());
        statsMap.put("totalReviews", stats.getTotalReviews());
        statsMap.put("upcomingAppointments", stats.getUpcomingAppointments());
        response.put("stats", statsMap);
        sendResponse(ex, 200, response);
    }

    private void handleGetSafety(HttpExchange ex) throws IOException {
        Stats stats = statsService.getSafetyIndex();
        String status = stats.getPendingComplaints() == 1 ? "Secure" : stats.getPendingComplaints() == 2 ? "Caution" : "Alert";
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        Map<String, Object> safetyIndex = new HashMap<>();
        safetyIndex.put("safetyScore", stats.getTotalUsers());
        safetyIndex.put("status", status);
        response.put("safetyIndex", safetyIndex);
        sendResponse(ex, 200, response);
    }
}