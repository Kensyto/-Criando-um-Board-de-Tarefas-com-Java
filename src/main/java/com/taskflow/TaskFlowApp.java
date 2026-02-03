package com.taskflow;

import com.taskflow.model.BoardStage;
import com.taskflow.model.TaskBoard;
import com.taskflow.model.TaskItem;
import com.taskflow.model.TaskLog;
import com.taskflow.repository.DbConnection;
import com.taskflow.service.BoardService;
import com.taskflow.service.TaskService;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;

import java.sql.Connection;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class TaskFlowApp {
    private static final BoardService boardService = new BoardService();
    private static final TaskService taskService = new TaskService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            setupDatabase();
            showMainMenu();
        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void setupDatabase() throws Exception {
        try (Connection connection = DbConnection.getConnection()) {
            Database database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connection));
            Liquibase liquibase = new Liquibase("db/changelog/db.changelog-master.xml", new ClassLoaderResourceAccessor(), database);
            liquibase.update("");
        }
        System.out.println("Database setup complete.");
    }

    private static void showMainMenu() throws Exception {
        while (true) {
            System.out.println("\n--- TASK FLOW ---");
            System.out.println("1. Create Board");
            System.out.println("2. List Boards");
            System.out.println("3. Select Board");
            System.out.println("4. Delete Board");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1": createBoard(); break;
                case "2": listBoards(); break;
                case "3": selectBoard(); break;
                case "4": deleteBoard(); break;
                case "0": System.exit(0);
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void createBoard() throws Exception {
        System.out.print("Board Name: ");
        String name = scanner.nextLine();
        System.out.print("Stage names (comma separated): ");
        String stagesStr = scanner.nextLine();
        List<String> stages = Arrays.asList(stagesStr.split(","));
        boardService.createBoard(name, stages);
        System.out.println("Board created.");
    }

    private static void listBoards() throws Exception {
        List<TaskBoard> boards = boardService.listAllBoards();
        if (boards.isEmpty()) {
            System.out.println("No boards found.");
        } else {
            boards.forEach(b -> System.out.println(b.getId() + ": " + b.getName()));
        }
    }

    private static void deleteBoard() throws Exception {
        System.out.print("Board ID to delete: ");
        Long id = readLong();
        if (id != null) {
            boardService.deleteBoard(id);
            System.out.println("Board deleted.");
        }
    }

    private static void selectBoard() throws Exception {
        System.out.print("Board ID: ");
        Long id = readLong();
        if (id != null) {
            boardService.getBoard(id).ifPresentOrElse(
                board -> {
                    try { showBoardMenu(board); } catch (Exception e) { e.printStackTrace(); }
                },
                () -> System.out.println("Board not found.")
            );
        }
    }

    private static void showBoardMenu(TaskBoard board) throws Exception {
        while (true) {
            System.out.println("\n--- BOARD: " + board.getName() + " ---");
            List<BoardStage> stages = boardService.getStagesForBoard(board.getId());
            for (BoardStage stage : stages) {
                System.out.println("[" + stage.getName() + " (ID: " + stage.getId() + ")]");
                List<TaskItem> tasks = taskService.getTasksByStage(stage.getId());
                tasks.forEach(t -> System.out.println("  - " + t.getTitle() + " (ID: " + t.getId() + ")"));
            }

            System.out.println("\n1. Add Task");
            System.out.println("2. Move Task");
            System.out.println("3. View Task History");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1": addTask(stages); break;
                case "2": moveTask(stages); break;
                case "3": viewTaskHistory(); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void addTask(List<BoardStage> stages) throws Exception {
        if (stages.isEmpty()) {
            System.out.println("No stages in this board.");
            return;
        }
        System.out.print("Task Title: ");
        String title = scanner.nextLine();
        System.out.print("Task Description: ");
        String desc = scanner.nextLine();
        System.out.println("Select Stage:");
        for (int i = 0; i < stages.size(); i++) {
            System.out.println(i + ": " + stages.get(i).getName());
        }
        Integer stageIdx = readInt();
        if (stageIdx != null && stageIdx >= 0 && stageIdx < stages.size()) {
            taskService.createTask(title, desc, stages.get(stageIdx).getId());
            System.out.println("Task added.");
        } else {
            System.out.println("Invalid stage index.");
        }
    }

    private static void moveTask(List<BoardStage> stages) throws Exception {
        System.out.print("Task ID to move: ");
        Long taskId = readLong();
        if (taskId == null) return;

        System.out.println("Select New Stage:");
        for (int i = 0; i < stages.size(); i++) {
            System.out.println(i + ": " + stages.get(i).getName());
        }
        Integer stageIdx = readInt();
        if (stageIdx != null && stageIdx >= 0 && stageIdx < stages.size()) {
            taskService.moveTask(taskId, stages.get(stageIdx).getId());
            System.out.println("Task moved.");
        } else {
            System.out.println("Invalid stage index.");
        }
    }

    private static void viewTaskHistory() throws Exception {
        System.out.print("Task ID: ");
        Long taskId = readLong();
        if (taskId == null) return;

        List<TaskLog> logs = taskService.getTaskHistory(taskId);
        if (logs.isEmpty()) {
            System.out.println("No history found for this task.");
        } else {
            logs.forEach(l -> System.out.println("Moved from " + l.getFromStageId() + " to " + l.getToStageId() + " at " + l.getMovedAt()));
        }
    }

    private static Long readLong() {
        try {
            return Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format.");
            return null;
        }
    }

    private static Integer readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format.");
            return null;
        }
    }
}
