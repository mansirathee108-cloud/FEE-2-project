package com.oakridge.service;

import com.oakridge.dao.AppointmentDao;
import com.oakridge.exception.ValidationException;
import com.oakridge.model.Appointment;
import java.util.*;
import java.util.stream.Collectors;

public class AppointmentService {
    private final AppointmentDao appointmentDao = new AppointmentDao();

    public Appointment create(int userId, String appointmentType, String appointmentDate, String notes) {
        if (appointmentType == null || appointmentType.trim().isEmpty()) {
            throw new ValidationException("Appointment type is required");
        }
        if (appointmentDate == null || appointmentDate.trim().isEmpty()) {
            throw new ValidationException("Appointment date is required");
        }

        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setAppointmentType(appointmentType.trim());
        appointment.setAppointmentDate(appointmentDate.trim());
        appointment.setNotes(notes != null ? notes.trim() : "");
        appointment.setStatus("BOOKED");

        return appointmentDao.save(appointment);
    }

    public List<Appointment> getByUserId(int userId) {
        return appointmentDao.findByUserId(userId);
    }

    public List<Appointment> getUpcoming(int limit) {
        return appointmentDao.findUpcoming(limit);
    }

    public List<Appointment> getUpcomingSorted() {
        List<Appointment> all = appointmentDao.findAll();
        return all.stream()
                .filter(a -> "BOOKED".equals(a.getStatus()))
                .sorted(Comparator.comparing(Appointment::getAppointmentDate))
                .collect(Collectors.toList());
    }

    public Queue<Appointment> getAppointmentQueue(int limit) {
        List<Appointment> upcoming = getUpcomingSorted();
        Queue<Appointment> queue = new PriorityQueue<>(Comparator.comparing(Appointment::getAppointmentDate));
        queue.addAll(upcoming.subList(0, Math.min(limit, upcoming.size())));
        return queue;
    }
}