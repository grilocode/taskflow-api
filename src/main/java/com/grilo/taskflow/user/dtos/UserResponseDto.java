package com.grilo.taskflow.user.dtos;

import com.grilo.taskflow.user.entity.User;

public record UserResponseDto(Long id, String name, String email) {

    public UserResponseDto(User user){
        this(user.getId(), user.getName(), user.getEmail());
    }
}
