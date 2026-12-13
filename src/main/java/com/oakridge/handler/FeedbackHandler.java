package com.oakridge.handler;

import com.oakridge.model.Feedback;
import com.oakridge.service.FeedbackService;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.*;

public class FeedbackHandler extends BaseHandler {
    private final FeedbackService feedbackService = new FeedbackService();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        String method = ex.getRequestMethod();
        if ("POST".equals(method)) {
            handleCreate(ex);
        } else if ("GET".equals(method)) {
            handleGetAll(ex);
        } else {
            sendError(ex, 405, "Method not allowed");
        }
    }

    private void handleCreate(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        CreateRequest req = parseBody(ex, CreateRequest.class);
        Feedback feedback = feedbackService.create(userId, req.restaurantName, req.rating, req.reviewText, req.isComplaint);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("feedbackId", feedback.getId());
        sendResponse(ex, 200, response);
    }

    private void handleGetAll(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        String restaurantName = null;
        if (query != null && query.contains("restaurant=")) {
            restaurantName = query.split("restaurant=")[1].split("&")[0];
            restaurantName = java.net.URLDecoder.decode(restaurantName, java.nio.charset.StandardCharsets.UTF_8);
        }

        List<Feedback> feedbacks = feedbackService.getAll(restaurantName);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Feedback f : feedbacks) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", f.getId());
            map.put("restaurantName", f.getRestaurantName());
            map.put("rating", f.getRating());
            map.put("reviewText", f.getReviewText());
            map.put("isComplaint", f.isComplaint());
            map.put("createdAt", f.getCreatedAt());
            map.put("username", f.getUsername());
            result.add(map);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("feedback", result);
        sendResponse(ex, 200, response);
    }

    public static class CreateRequest {
        public String restaurantName;
        public int rating;
        public String reviewText;
        public boolean isComplaint;
    }
}