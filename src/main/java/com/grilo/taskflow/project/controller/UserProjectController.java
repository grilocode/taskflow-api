package com.grilo.taskflow.project.controller;

import com.grilo.taskflow.project.dtos.ProjectRequestDto;
import com.grilo.taskflow.project.dtos.ProjectResponseDto;
import com.grilo.taskflow.project.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/{userId}/projects")
public class UserProjectController {

    private final ProjectService projectService;

    public UserProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDto> createProject(
            @PathVariable Long userId,
            @RequestBody @Valid ProjectRequestDto projectRequestDto) {

        ProjectResponseDto createdProject = projectService.saveProject(userId, projectRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }
}
