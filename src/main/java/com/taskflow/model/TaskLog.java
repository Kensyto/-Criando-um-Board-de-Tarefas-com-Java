package com.taskflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskLog {
    private Long id;
    private Long taskId;
    private Long fromStageId;
    private Long toStageId;
    private LocalDateTime movedAt;
}
