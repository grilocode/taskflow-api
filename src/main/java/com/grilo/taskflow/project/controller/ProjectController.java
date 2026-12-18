package com.grilo.taskflow.project.controller;

import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.project.dtos.ProjectRequestDto;
import com.grilo.taskflow.project.dtos.ProjectResponseDto;
import com.grilo.taskflow.project.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDto> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId)
                        .orElseThrow(() -> new ResourceNotFoundException("Project not found.")));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDto> updateProject(@PathVariable Long projectId, @RequestBody @Valid ProjectRequestDto projectRequestDto) {
        return ResponseEntity.ok(projectService.updateProject(projectId, projectRequestDto));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long projectId) {
        projectService.deleteProject(projectId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/archive")
    public ResponseEntity<Void> archiveProject(@PathVariable Long id) {
        projectService.archiveProject(id);

        return ResponseEntity.noContent().build();
    }
}