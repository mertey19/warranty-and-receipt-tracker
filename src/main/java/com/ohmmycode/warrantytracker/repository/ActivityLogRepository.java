package com.ohmmycode.warrantytracker.repository;

import com.ohmmycode.warrantytracker.model.ActivityLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogRepository {

    private final DatabaseManager databaseManager;

    public ActivityLogRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public ActivityLog save(ActivityLog log) throws SQLException {
        String sql = "INSERT INTO activity_logs (action, details, created_at) VALUES (?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, log.getAction());
            ps.setString(2, log.getDetails());
            ps.setString(3, now.toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    log.setId(keys.getLong(1));
                }
            }
            log.setCreatedAt(now);
            return log;
        }
    }

    public List<ActivityLog> findRecent(int limit) throws SQLException {
        String sql = "SELECT * FROM activity_logs ORDER BY created_at DESC LIMIT ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<ActivityLog> logs = new ArrayList<>();
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
                return logs;
            }
        }
    }

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getLong("id"));
        log.setAction(rs.getString("action"));
        log.setDetails(rs.getString("details"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            log.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        return log;
    }
}
