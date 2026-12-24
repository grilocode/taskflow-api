package com.grilo.taskflow.security.dtos;

public record TokenResponseDto(String token, long expiresIn) {
}