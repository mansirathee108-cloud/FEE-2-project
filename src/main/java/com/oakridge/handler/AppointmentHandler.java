package com.oakridge.handler;

import com.oakridge.model.Appointment;
import com.oakridge.service.AppointmentService;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.*;

public class AppointmentHandler extends BaseHandler {
    private final AppointmentService appointmentService = new AppointmentService();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        if ("POST".equals(method) && path.endsWith("/appointment")) {
            handleCreate(ex);
        } else if ("GET".equals(method) && path.endsWith("/appointments")) {
            handleGetByUser(ex);
        } else if ("GET".equals(method) && path.endsWith("/upcoming")) {
            handleGetUpcoming(ex);
        } else {
            sendError(ex, 405, "Method not allowed");
        }
    }

    private void handleCreate(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        CreateRequest req = parseBody(ex, CreateRequest.class);
        Appointment appointment = appointmentService.create(userId, req.appointmentType, req.appointmentDate, req.notes);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("appointmentId", appointment.getId());
        sendResponse(ex, 200, response);
    }

    private void handleGetByUser(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        List<Appointment> appointments = appointmentService.getByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Appointment a : appointments) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("appointmentType", a.getAppointmentType());
            map.put("appointmentDate", a.getAppointmentDate());
            map.put("status", a.getStatus());
            map.put("notes", a.getNotes());
            map.put("createdAt", a.getCreatedAt());
            result.add(map);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("appointments", result);
        sendResponse(ex, 200, response);
    }

    private void handleGetUpcoming(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        int limit = 10;
        if (query != null && query.contains("limit=")) {
            limit = Integer.parseInt(query.split("limit=")[1].split("&")[0]);
        }

        List<Appointment> appointments = appointmentService.getUpcoming(limit);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Appointment a : appointments) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("appointmentType", a.getAppointmentType());
            map.put("appointmentDate", a.getAppointmentDate());
            map.put("status", a.getStatus());
            map.put("notes", a.getNotes());
            map.put("username", a.getUsername());
            result.add(map);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("appointments", result);
        sendResponse(ex, 200, response);
    }

    public static class CreateRequest {
        public String appointmentType;
        public String appointmentDate;
        public String notes;
    }
}