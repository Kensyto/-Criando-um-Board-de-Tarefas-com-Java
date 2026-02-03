package com.taskflow.service;

import com.taskflow.model.*;
import com.taskflow.repository.DbConnection;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskFlowTest {
    private static BoardService boardService = new BoardService();
    private static TaskService taskService = new TaskService();

    @BeforeAll
    static void setup() throws Exception {
        Connection connection = DbConnection.getConnection();
        Database database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connection));
        Liquibase liquibase = new Liquibase("db/changelog/db.changelog-master.xml", new ClassLoaderResourceAccessor(), database);
        liquibase.dropAll();
        liquibase.update("");
        connection.close();
    }

    @Test
    void testBoardAndTaskFlow() throws Exception {
        // 1. Create Board
        TaskBoard board = boardService.createBoard("Dev Board", Arrays.asList("Backlog", "In Progress", "Done"));
        List<BoardStage> stages = boardService.getStagesForBoard(board.getId());
        assertEquals(3, stages.size());

        Long backlogId = stages.get(0).getId();
        Long inProgressId = stages.get(1).getId();

        // 2. Create Task
        TaskItem task = taskService.createTask("Setup project", "Install dependencies", backlogId);
        assertNotNull(task.getId());
        assertEquals(backlogId, task.getStageId());

        // 3. Move Task
        taskService.moveTask(task.getId(), inProgressId);

        // 4. Verify History
        List<TaskLog> history = taskService.getTaskHistory(task.getId());
        assertEquals(2, history.size()); // Creation log + Move log

        assertEquals(backlogId, history.get(1).getFromStageId());
        assertEquals(inProgressId, history.get(1).getToStageId());
    }
}
