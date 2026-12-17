package com.grilo.taskflow.comment.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CommentCreateRequestDto(@NotBlank String content, @NotNull Long taskId, @NotNull Long userId) {
}
