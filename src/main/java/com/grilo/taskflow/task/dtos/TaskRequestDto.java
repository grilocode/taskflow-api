package com.grilo.taskflow.task.dtos;

import com.grilo.taskflow.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record TaskRequestDto(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Priority priority,
        LocalDateTime dueDate
) {
}
