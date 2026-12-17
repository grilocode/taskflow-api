package com.grilo.taskflow.task.controller;

import com.grilo.taskflow.task.dtos.TaskRequestDto;
import com.grilo.taskflow.task.dtos.TaskResponseDto;
import com.grilo.taskflow.task.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects/{projectId}/tasks")
public class ProjectTaskController {

    private final TaskService taskService;

    public ProjectTaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDto> createTask(
            @PathVariable Long projectId,
            @RequestBody @Valid TaskRequestDto taskRequestDto) {

        TaskResponseDto taskResponse = taskService.saveTask(projectId, taskRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(taskResponse);
    }
}