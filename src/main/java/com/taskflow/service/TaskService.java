package com.taskflow.service;

import com.taskflow.model.TaskItem;
import com.taskflow.model.TaskLog;
import com.taskflow.repository.TaskItemRepository;
import com.taskflow.repository.TaskLogRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TaskService {
    private final TaskItemRepository taskRepository = new TaskItemRepository();
    private final TaskLogRepository logRepository = new TaskLogRepository();

    public TaskItem createTask(String title, String description, Long stageId) throws SQLException {
        TaskItem task = TaskItem.builder()
                .title(title)
                .description(description)
                .stageId(stageId)
                .build();
        task = taskRepository.save(task);

        TaskLog log = TaskLog.builder()
                .taskId(task.getId())
                .fromStageId(null)
                .toStageId(stageId)
                .build();
        logRepository.save(log);

        return task;
    }

    public void moveTask(Long taskId, Long newStageId) throws SQLException {
        Optional<TaskItem> taskOpt = taskRepository.findById(taskId);
        if (taskOpt.isPresent()) {
            TaskItem task = taskOpt.get();
            Long oldStageId = task.getStageId();

            taskRepository.updateStage(taskId, newStageId);

            TaskLog log = TaskLog.builder()
                    .taskId(taskId)
                    .fromStageId(oldStageId)
                    .toStageId(newStageId)
                    .build();
            logRepository.save(log);
        }
    }

    public List<TaskItem> getTasksByStage(Long stageId) throws SQLException {
        return taskRepository.findByStageId(stageId);
    }

    public List<TaskLog> getTaskHistory(Long taskId) throws SQLException {
        return logRepository.findByTaskId(taskId);
    }
}
