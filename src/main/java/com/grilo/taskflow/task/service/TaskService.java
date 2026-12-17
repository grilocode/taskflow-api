package com.grilo.taskflow.task.service;

import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.project.exception.ProjectNotFoundException;
import com.grilo.taskflow.project.repository.ProjectRepository;
import com.grilo.taskflow.task.dtos.TaskRequestDto;
import com.grilo.taskflow.task.dtos.TaskResponseDto;
import com.grilo.taskflow.task.entity.Task;
import com.grilo.taskflow.task.exception.TaskNotFoundException;
import com.grilo.taskflow.task.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public Optional<TaskResponseDto> getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(TaskResponseDto::new);
    }

    @Transactional
    public TaskResponseDto saveTask(Long projectId, TaskRequestDto taskRequestDto) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found."));

        Task task = new Task();
        task.setTitle(taskRequestDto.title());
        task.setDescription(taskRequestDto.description());
        task.setStatus(taskRequestDto.status());
        task.setPriority(taskRequestDto.priority());
        task.setDueDate(taskRequestDto.dueDate());
        task.setProject(project);

        return new TaskResponseDto(taskRepository.save(task));
    }

    @Transactional
    public TaskResponseDto updateTask(Long id, TaskRequestDto taskRequestDto) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found."));

        task.setTitle(taskRequestDto.title());
        task.setDescription(taskRequestDto.description());
        task.setStatus(taskRequestDto.status());
        task.setPriority(taskRequestDto.priority());
        task.setDueDate(taskRequestDto.dueDate());

        return new TaskResponseDto(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        if(!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task not found.");
        }

        taskRepository.deleteById(id);
    }
}