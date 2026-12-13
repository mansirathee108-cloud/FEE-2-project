package com.oakridge.util;

import com.oakridge.model.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ReportGenerator {
    public <T> Map<String, Long> countBy(Class<T> type, Function<T, String> classifier) {
        List<T> items = fetchAll(type);
        return items.stream()
                .collect(Collectors.groupingBy(classifier, Collectors.counting()));
    }

    public <T extends Model> Map<String, Long> countByModel(Class<T> type, Function<T, String> classifier) {
        List<T> items = fetchAll(type);
        return items.stream()
                .collect(Collectors.groupingBy(classifier, Collectors.counting()));
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> fetchAll(Class<T> type) {
        if (type == User.class) {
            return (List<T>) new com.oakridge.dao.UserDao().findAll();
        } else if (type == Submission.class) {
            return (List<T>) new com.oakridge.dao.SubmissionDao().findAll();
        } else if (type == Feedback.class) {
            return (List<T>) new com.oakridge.dao.FeedbackDao().findAll();
        } else if (type == Appointment.class) {
            return (List<T>) new com.oakridge.dao.AppointmentDao().findAll();
        }
        return Collections.emptyList();
    }

    public interface Model {}

    static {
        User.class.getInterfaces();
    }

    public static void main(String[] args) {
        ReportGenerator gen = new ReportGenerator();

        System.out.println("=== Submissions by Source ===");
        Map<String, Long> bySource = gen.countBy(Submission.class, Submission::getSource);
        bySource.forEach((k, v) -> System.out.println(k + ": " + v));

        System.out.println("\n=== Users by Role ===");
        Map<String, Long> byRole = gen.countBy(User.class, User::getRole);
        byRole.forEach((k, v) -> System.out.println(k + ": " + v));

        System.out.println("\n=== Feedback by Rating ===");
        Map<String, Long> byRating = gen.countBy(Feedback.class, f -> String.valueOf(f.getRating()));
        byRating.forEach((k, v) -> System.out.println(k + ": " + v));

        System.out.println("\n=== Appointments by Type ===");
        Map<String, Long> byType = gen.countBy(Appointment.class, Appointment::getAppointmentType);
        byType.forEach((k, v) -> System.out.println(k + ": " + v));
    }
}