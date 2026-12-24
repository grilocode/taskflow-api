package com.grilo.taskflow.security.dtos;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequestDto(@NotBlank String name, @NotBlank String email, @NotBlank String password) {
}