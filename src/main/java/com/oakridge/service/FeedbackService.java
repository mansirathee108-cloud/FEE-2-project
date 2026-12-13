package com.oakridge.service;

import com.oakridge.dao.FeedbackDao;
import com.oakridge.exception.ValidationException;
import com.oakridge.model.Feedback;
import java.util.*;
import java.util.stream.Collectors;

public class FeedbackService {
    private final FeedbackDao feedbackDao = new FeedbackDao();

    public Feedback create(int userId, String restaurantName, int rating, String reviewText, boolean isComplaint) {
        if (restaurantName == null || restaurantName.trim().isEmpty()) {
            throw new ValidationException("Restaurant name is required");
        }
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be between 1 and 5");
        }
        if (reviewText != null && reviewText.length() > 5000) {
            throw new ValidationException("Review text too long");
        }

        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setRestaurantName(restaurantName.trim());
        feedback.setRating(rating);
        feedback.setReviewText(reviewText != null ? reviewText.trim() : "");
        feedback.setComplaint(isComplaint);

        return feedbackDao.save(feedback);
    }

    public List<Feedback> getAll(String restaurantName) {
        if (restaurantName != null && !restaurantName.trim().isEmpty()) {
            return feedbackDao.findByRestaurant(restaurantName.trim());
        }
        return feedbackDao.findAll();
    }

    public double getAverageRating() {
        List<Feedback> all = feedbackDao.findAll();
        if (all.isEmpty()) return 0.0;
        return all.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);
    }

    public Set<Integer> getUniqueRatingsSorted() {
        List<Feedback> all = feedbackDao.findAll();
        return all.stream()
                .map(Feedback::getRating)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public Map<String, Long> getRatingDistribution() {
        List<Feedback> all = feedbackDao.findAll();
        return all.stream()
                .collect(Collectors.groupingBy(f -> String.valueOf(f.getRating()), Collectors.counting()));
    }
}