package com.oakridge.model;

import java.util.Objects;

public class User implements Auditable {
    private int id;
    private String username;
    private String passwordHash;
    private String role;
    private boolean isActive;
    private String createdAt;

    public User() {}

    public User(int id, String username, String passwordHash, String role, boolean isActive, String createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id &&
               isActive == user.isActive &&
               Objects.equals(username, user.username) &&
               Objects.equals(passwordHash, user.passwordHash) &&
               Objects.equals(role, user.role) &&
               Objects.equals(createdAt, user.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, passwordHash, role, isActive, createdAt);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role='" + role + "', isActive=" + isActive + ", createdAt='" + createdAt + "'}";
    }

    @Override
    public String getAuditAction() {
        return "USER_ACCESS";
    }

    @Override
    public String getAuditDetails() {
        return "User ID: " + id + ", Username: " + username + ", Role: " + role;
    }
}