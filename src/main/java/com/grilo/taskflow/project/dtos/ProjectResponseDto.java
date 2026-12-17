package com.grilo.taskflow.project.dtos;

import com.grilo.taskflow.project.entity.Project;

public record ProjectResponseDto(Long id, String name, String description) {

    public ProjectResponseDto(Project project) {
        this(project.getId(), project.getName(), project.getDescription());
    }
}
