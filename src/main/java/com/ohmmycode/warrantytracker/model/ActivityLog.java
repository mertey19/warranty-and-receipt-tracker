package com.ohmmycode.warrantytracker.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ActivityLog {

    private Long id;
    private String action;
    private String details;
    private LocalDateTime createdAt;

    public ActivityLog() {
    }

    public ActivityLog(Long id, String action, String details, LocalDateTime createdAt) {
        this.id = id;
        this.action = action;
        this.details = details;
        this.createdAt = createdAt;
    }

    public ActivityLog(String action, String details) {
        this.action = action;
        this.details = details;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ActivityLog that = (ActivityLog) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
