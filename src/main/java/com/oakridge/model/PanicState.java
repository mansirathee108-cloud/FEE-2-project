package com.oakridge.model;

import java.util.Objects;

public class PanicState {
    private boolean panicActive;
    private String updatedAt;
    private int updatedBy;

    public PanicState() {}

    public PanicState(boolean panicActive, String updatedAt, int updatedBy) {
        this.panicActive = panicActive;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }

    public boolean isPanicActive() { return panicActive; }
    public void setPanicActive(boolean panicActive) { this.panicActive = panicActive; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public int getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(int updatedBy) { this.updatedBy = updatedBy; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PanicState that = (PanicState) o;
        return panicActive == that.panicActive &&
               updatedBy == that.updatedBy &&
               Objects.equals(updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(panicActive, updatedAt, updatedBy);
    }

    @Override
    public String toString() {
        return "PanicState{panicActive=" + panicActive + ", updatedAt='" + updatedAt + "', updatedBy=" + updatedBy + "}";
    }
}