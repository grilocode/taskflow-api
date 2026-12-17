package com.grilo.taskflow.comment.dtos;

import jakarta.validation.constraints.NotBlank;

public record CommentUpdateRequestDto(@NotBlank String content) {
}
