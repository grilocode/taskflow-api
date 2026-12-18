package com.grilo.taskflow.project.dtos;

import com.grilo.taskflow.project.entity.Project;

public record ProjectResponseDto(Long id, String name, String description, boolean archived) {

    public ProjectResponseDto(Project project) {
        this(project.getId(), project.getName(), project.getDescription(), project.isArchived());
    }
}
