package com.ohmmycode.warrantytracker.service;

import com.ohmmycode.warrantytracker.model.ActivityLog;
import com.ohmmycode.warrantytracker.repository.ActivityLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class ActivityLogService {

    private static final Logger log = LoggerFactory.getLogger(ActivityLogService.class);

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public void log(String action, String details) {
        try {
            activityLogRepository.save(new ActivityLog(action, details));
            log.debug("Activity logged: {} - {}", action, details);
        } catch (SQLException e) {
            log.error("Failed to log activity: {} - {}", action, details, e);
        }
    }

    public List<ActivityLog> getRecent(int limit) throws SQLException {
        return activityLogRepository.findRecent(limit);
    }
}
