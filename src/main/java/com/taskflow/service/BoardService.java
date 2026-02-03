package com.taskflow.service;

import com.taskflow.model.BoardStage;
import com.taskflow.model.TaskBoard;
import com.taskflow.repository.BoardStageRepository;
import com.taskflow.repository.TaskBoardRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BoardService {
    private final TaskBoardRepository boardRepository = new TaskBoardRepository();
    private final BoardStageRepository stageRepository = new BoardStageRepository();

    public TaskBoard createBoard(String name, List<String> stageNames) throws SQLException {
        TaskBoard board = TaskBoard.builder().name(name).build();
        board = boardRepository.save(board);

        for (int i = 0; i < stageNames.size(); i++) {
            BoardStage stage = BoardStage.builder()
                    .name(stageNames.get(i))
                    .boardId(board.getId())
                    .orderIndex(i)
                    .build();
            stageRepository.save(stage);
        }
        return board;
    }

    public List<TaskBoard> listAllBoards() throws SQLException {
        return boardRepository.findAll();
    }

    public Optional<TaskBoard> getBoard(Long id) throws SQLException {
        return boardRepository.findById(id);
    }

    public List<BoardStage> getStagesForBoard(Long boardId) throws SQLException {
        return stageRepository.findByBoardId(boardId);
    }

    public void deleteBoard(Long id) throws SQLException {
        boardRepository.delete(id);
    }
}
