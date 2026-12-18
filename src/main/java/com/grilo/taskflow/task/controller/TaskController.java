package com.grilo.taskflow.task.controller;

import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.task.dtos.TaskRequestDto;
import com.grilo.taskflow.task.dtos.TaskResponseDto;
import com.grilo.taskflow.task.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> getTaskById(@PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.getTaskById(taskId)
                        .orElseThrow(() -> new ResourceNotFoundException("Task not found.")));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> updateTask(@PathVariable Long taskId, @RequestBody @Valid TaskRequestDto taskRequestDto) {
        return ResponseEntity.ok(taskService.updateTask(taskId, taskRequestDto));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);

        return ResponseEntity.noContent().build();
    }
}