package com.oakridge.service;

import com.oakridge.dao.SubmissionDao;
import com.oakridge.exception.ValidationException;
import com.oakridge.model.Submission;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SubmissionService {
    private final SubmissionDao submissionDao = new SubmissionDao();

    public Submission create(int userId, String source, String type, String text) {
        if (source == null || source.trim().isEmpty()) {
            throw new ValidationException("Source is required");
        }
        if (type == null || type.trim().isEmpty()) {
            throw new ValidationException("Type is required");
        }
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Text is required");
        }
        if (text.length() > 5000) {
            throw new ValidationException("Text too long");
        }

        Submission submission = new Submission();
        submission.setUserId(userId);
        submission.setSource(source.trim());
        submission.setType(type.trim());
        submission.setText(text.trim());
        submission.setStatus("PENDING");

        return submissionDao.save(submission);
    }

    public List<Submission> getAll(String role, int userId) {
        List<Submission> all = submissionDao.findByRoleAndUserId(role, userId);
        return new ArrayList<>(all);
    }

    public Set<String> getUniqueSources() {
        List<Submission> all = submissionDao.findAll();
        return all.stream()
                .map(Submission::getSource)
                .collect(Collectors.toCollection(HashSet::new));
    }

    public long countBySource() {
        List<Submission> all = submissionDao.findAll();
        return all.stream()
                .collect(Collectors.groupingBy(Submission::getSource, Collectors.counting()))
                .values().stream()
                .mapToLong(Long::longValue)
                .sum();
    }
}