package com.taskflow.repository;

import com.taskflow.model.TaskLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskLogRepository {

    public void save(TaskLog log) throws SQLException {
        String sql = "INSERT INTO task_logs (task_id, from_stage_id, to_stage_id) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, log.getTaskId());
            if (log.getFromStageId() != null) {
                stmt.setLong(2, log.getFromStageId());
            } else {
                stmt.setNull(2, Types.BIGINT);
            }
            stmt.setLong(3, log.getToStageId());
            stmt.executeUpdate();
        }
    }

    public List<TaskLog> findByTaskId(Long taskId) throws SQLException {
        List<TaskLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM task_logs WHERE task_id = ? ORDER BY moved_at";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, taskId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(new TaskLog(
                            rs.getLong("id"),
                            rs.getLong("task_id"),
                            rs.getObject("from_stage_id") != null ? rs.getLong("from_stage_id") : null,
                            rs.getLong("to_stage_id"),
                            rs.getTimestamp("moved_at").toLocalDateTime()
                    ));
                }
            }
        }
        return logs;
    }
}
