package com.oakridge.model;

import java.util.Objects;

public class Appointment {
    private long id;
    private int userId;
    private String appointmentType;
    private String appointmentDate;
    private String status;
    private String notes;
    private String createdAt;
    private String username;

    public Appointment() {}

    public Appointment(long id, int userId, String appointmentType, String appointmentDate, String status, String notes, String createdAt, String username) {
        this.id = id;
        this.userId = userId;
        this.appointmentType = appointmentType;
        this.appointmentDate = appointmentDate;
        this.status = status;
        this.notes = notes;
        this.createdAt = createdAt;
        this.username = username;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType; }

    public String getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Appointment that = (Appointment) o;
        return id == that.id &&
               userId == that.userId &&
               Objects.equals(appointmentType, that.appointmentType) &&
               Objects.equals(appointmentDate, that.appointmentDate) &&
               Objects.equals(status, that.status) &&
               Objects.equals(notes, that.notes) &&
               Objects.equals(createdAt, that.createdAt) &&
               Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, appointmentType, appointmentDate, status, notes, createdAt, username);
    }

    @Override
    public String toString() {
        return "Appointment{id=" + id + ", userId=" + userId + ", appointmentType='" + appointmentType + "', appointmentDate='" + appointmentDate + "', status='" + status + "', notes='" + notes + "', createdAt='" + createdAt + "', username='" + username + "'}";
    }
}