package com.oakridge.handler;

import com.oakridge.dao.SubmissionDao;
import com.oakridge.model.Report;
import com.oakridge.model.Submission;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.*;

public class ReportHandler extends BaseHandler {
    private final SubmissionDao submissionDao = new SubmissionDao();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        if (!"GET".equals(ex.getRequestMethod())) {
            sendError(ex, 405, "Method not allowed");
            return;
        }

        List<Submission> submissions = submissionDao.findAll();
        List<Report> reports = new ArrayList<>();
        for (Submission s : submissions) {
            reports.add(Report.fromSubmission(s));
        }

        // Polymorphic processing
        List<Map<String, Object>> result = new ArrayList<>();
        for (Report r : reports) {
            Map<String, Object> map = new HashMap<>();
            map.put("type", r.getType());
            map.put("id", r.getId());
            map.put("userId", r.getUserId());
            map.put("submittedAt", r.getSubmittedAt());
            map.put("text", r.getText());
            // Type-specific fields
            if (r instanceof com.oakridge.model.FirReport) {
                map.put("crimeType", ((com.oakridge.model.FirReport) r).getCrimeType());
            } else if (r instanceof com.oakridge.model.BriberyReport) {
                map.put("amount", ((com.oakridge.model.BriberyReport) r).getAmount());
            } else if (r instanceof com.oakridge.model.FoodReport) {
                map.put("restaurantName", ((com.oakridge.model.FoodReport) r).getRestaurantName());
            }
            result.add(map);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("reports", result);
        sendResponse(ex, 200, response);
    }
}