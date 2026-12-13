package com.oakridge.model;

public interface Auditable {
    String getAuditAction();
    String getAuditDetails();
}