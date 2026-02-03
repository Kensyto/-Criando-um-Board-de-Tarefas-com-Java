package com.taskflow.repository;

import com.taskflow.model.BoardStage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BoardStageRepository {

    public BoardStage save(BoardStage stage) throws SQLException {
        String sql = "INSERT INTO board_stages (name, board_id, order_index) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, stage.getName());
            stmt.setLong(2, stage.getBoardId());
            stmt.setInt(3, stage.getOrderIndex());
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    stage.setId(generatedKeys.getLong(1));
                }
            }
        }
        return stage;
    }

    public List<BoardStage> findByBoardId(Long boardId) throws SQLException {
        List<BoardStage> stages = new ArrayList<>();
        String sql = "SELECT * FROM board_stages WHERE board_id = ? ORDER BY order_index";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, boardId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stages.add(new BoardStage(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getLong("board_id"),
                            rs.getInt("order_index")
                    ));
                }
            }
        }
        return stages;
    }
}
