package com.oakridge.service;

import com.oakridge.dao.*;
import com.oakridge.model.*;
import com.oakridge.util.FileUtil;
import java.nio.file.Path;
import java.util.*;

public class ExportService {
    private final SubmissionDao submissionDao = new SubmissionDao();
    private final FeedbackDao feedbackDao = new FeedbackDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();

    public void exportSubmissionsToCsv(Path path) throws Exception {
        List<Submission> submissions = submissionDao.findAll();
        FileUtil.writeCsv(path, submissions, s -> new String[]{
            String.valueOf(s.getId()),
            String.valueOf(s.getUserId()),
            escapeCsv(s.getSource()),
            escapeCsv(s.getType()),
            escapeCsv(s.getText()),
            escapeCsv(s.getStatus()),
            escapeCsv(s.getSubmittedAt()),
            escapeCsv(s.getUsername())
        });
    }

    public void exportFeedbackToCsv(Path path) throws Exception {
        List<Feedback> feedbacks = feedbackDao.findAll();
        FileUtil.writeCsv(path, feedbacks, f -> new String[]{
            String.valueOf(f.getId()),
            String.valueOf(f.getUserId()),
            escapeCsv(f.getRestaurantName()),
            String.valueOf(f.getRating()),
            escapeCsv(f.getReviewText()),
            String.valueOf(f.isComplaint()),
            escapeCsv(f.getCreatedAt()),
            escapeCsv(f.getUsername())
        });
    }

    public void exportAppointmentsToCsv(Path path) throws Exception {
        List<Appointment> appointments = appointmentDao.findAll();
        FileUtil.writeCsv(path, appointments, a -> new String[]{
            String.valueOf(a.getId()),
            String.valueOf(a.getUserId()),
            escapeCsv(a.getAppointmentType()),
            escapeCsv(a.getAppointmentDate()),
            escapeCsv(a.getStatus()),
            escapeCsv(a.getNotes()),
            escapeCsv(a.getCreatedAt()),
            escapeCsv(a.getUsername())
        });
    }

    public int importSubmissionsFromCsv(Path path) throws Exception {
        List<Map<String, String>> records = FileUtil.readCsv(path);
        int imported = 0;
        for (Map<String, String> record : records) {
            try {
                String source = record.get("source");
                String type = record.get("type");
                String text = record.get("text");
                if (source != null && type != null && text != null) {
                    Submission s = new Submission();
                    s.setSource(source);
                    s.setType(type);
                    s.setText(text);
                    s.setStatus("PENDING");
                    s.setUserId(1);
                    submissionDao.save(s);
                    imported++;
                }
            } catch (Exception ignored) {}
        }
        return imported;
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}