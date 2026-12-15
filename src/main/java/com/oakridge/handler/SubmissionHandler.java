package com.oakridge.handler;

import com.oakridge.model.Submission;
import com.oakridge.service.SubmissionService;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.*;

public class SubmissionHandler extends BaseHandler {
    private final SubmissionService submissionService = new SubmissionService();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        String method = ex.getRequestMethod();
        if ("POST".equals(method)) {
            handleCreate(ex);
        } else if ("GET".equals(method)) {
            handleGetAll(ex);
        } else if ("DELETE".equals(method)) {
            handleDeleteAll(ex);
        } else {
            sendError(ex, 405, "Method not allowed");
        }
    }

    private void handleCreate(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        CreateRequest req = parseBody(ex, CreateRequest.class);
        Submission submission = submissionService.create(userId, req.source, req.type, req.text);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("submissionId", submission.getId());
        sendResponse(ex, 200, response);
    }

    private void handleGetAll(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        String role = getUserRole(userId);
        List<Submission> submissions = submissionService.getAll(role, userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Submission s : submissions) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("source", s.getSource());
            map.put("type", s.getType());
            map.put("text", s.getText());
            map.put("status", s.getStatus());
            map.put("submittedAt", s.getSubmittedAt());
            map.put("username", s.getUsername());
            result.add(map);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("submissions", result);
        sendResponse(ex, 200, response);
    }

    private void handleDeleteAll(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        String role = getUserRole(userId);
        if (!"MAYOR".equals(role)) {
            sendError(ex, 403, "Only mayor can delete all submissions");
            return;
        }

        int deleted = submissionService.deleteAll();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("deleted", deleted);
        sendResponse(ex, 200, response);
    }

    private String getUserRole(Integer userId) {
        com.oakridge.dao.UserDao userDao = new com.oakridge.dao.UserDao();
        com.oakridge.model.User user = userDao.findById(userId);
        return user != null ? user.getRole() : "CITIZEN";
    }

    public static class CreateRequest {
        public String source;
        public String type;
        public String text;
    }
}