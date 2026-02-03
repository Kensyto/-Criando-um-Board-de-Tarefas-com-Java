package com.taskflow.repository;

import com.taskflow.model.TaskItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskItemRepository {

    public TaskItem save(TaskItem task) throws SQLException {
        String sql = "INSERT INTO task_items (title, description, stage_id) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setLong(3, task.getStageId());
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    task.setId(generatedKeys.getLong(1));
                }
            }
        }
        return task;
    }

    public void updateStage(Long taskId, Long newStageId) throws SQLException {
        String sql = "UPDATE task_items SET stage_id = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, newStageId);
            stmt.setLong(2, taskId);
            stmt.executeUpdate();
        }
    }

    public List<TaskItem> findByStageId(Long stageId) throws SQLException {
        List<TaskItem> tasks = new ArrayList<>();
        String sql = "SELECT * FROM task_items WHERE stage_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, stageId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tasks.add(new TaskItem(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getLong("stage_id")
                    ));
                }
            }
        }
        return tasks;
    }

    public Optional<TaskItem> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM task_items WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new TaskItem(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getLong("stage_id")
                    ));
                }
            }
        }
        return Optional.empty();
    }
}
