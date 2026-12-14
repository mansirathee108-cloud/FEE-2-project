package com.oakridge.model;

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

    public void setUpdatedBy(int updatedBy) { this.updatedBy = updatedBy; }

}