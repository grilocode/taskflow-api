package com.grilo.taskflow.task.dtos;

import com.grilo.taskflow.enums.Priority;
import com.grilo.taskflow.enums.Status;
import com.grilo.taskflow.task.entity.Task;

import java.time.LocalDateTime;

public record TaskResponseDto(
        Long id,
        String title,
        String description,
        Status status,
        Priority priority,
        LocalDateTime dueDate
) {
    public TaskResponseDto(Task task){
        this(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate());
    }
}
