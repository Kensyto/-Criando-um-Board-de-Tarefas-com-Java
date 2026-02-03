package com.taskflow.repository;

import com.taskflow.model.TaskBoard;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskBoardRepository {

    public TaskBoard save(TaskBoard board) throws SQLException {
        String sql = "INSERT INTO task_boards (name) VALUES (?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, board.getName());
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    board.setId(generatedKeys.getLong(1));
                }
            }
        }
        return board;
    }

    public List<TaskBoard> findAll() throws SQLException {
        List<TaskBoard> boards = new ArrayList<>();
        String sql = "SELECT * FROM task_boards";
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                boards.add(new TaskBoard(rs.getLong("id"), rs.getString("name")));
            }
        }
        return boards;
    }

    public Optional<TaskBoard> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM task_boards WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new TaskBoard(rs.getLong("id"), rs.getString("name")));
                }
            }
        }
        return Optional.empty();
    }

    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM task_boards WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }
}
