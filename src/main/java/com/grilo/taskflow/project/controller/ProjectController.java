package com.grilo.taskflow.project.controller;

import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.project.exception.ProjectNotFoundException;
import com.grilo.taskflow.project.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id)
                        .orElseThrow(() -> new ProjectNotFoundException("Project not found.")));
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody @Valid Project project) {
        Project createdProject = projectService.saveProject(project);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody @Valid Project project) {
        Project updatedProject = projectService.updateProject(id, project);

        return ResponseEntity.ok(updatedProject);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);

        return ResponseEntity.noContent().build();
    }
}