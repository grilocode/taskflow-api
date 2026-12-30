package com.grilo.taskflow.task.service;

import com.grilo.taskflow.enums.Status;
import com.grilo.taskflow.exception.BusinessException;
import com.grilo.taskflow.exception.ProjectArchivedException;
import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.project.repository.ProjectRepository;
import com.grilo.taskflow.task.dtos.TaskRequestDto;
import com.grilo.taskflow.task.dtos.TaskResponseDto;
import com.grilo.taskflow.task.entity.Task;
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
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if(project.isArchived()) {
            throw new ProjectArchivedException("Project is archived.");
        }

        Task task = new Task();
        task.setTitle(taskRequestDto.title());
        task.setDescription(taskRequestDto.description());
        task.setStatus(Status.PENDING);
        task.setPriority(taskRequestDto.priority());
        task.setDueDate(taskRequestDto.dueDate());
        task.setProject(project);

        return new TaskResponseDto(taskRepository.save(task));
    }

    @Transactional
    public TaskResponseDto updateTask(Long id, TaskRequestDto taskRequestDto) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found."));

        task.setTitle(taskRequestDto.title());
        task.setDescription(taskRequestDto.description());
        task.setPriority(taskRequestDto.priority());
        task.setDueDate(taskRequestDto.dueDate());

        return new TaskResponseDto(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        if(!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found.");
        }

        taskRepository.deleteById(id);
    }

    @Transactional
    public void completeTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found."));

        if (task.getStatus() == Status.CANCELLED) {
            throw new BusinessException("Canceled tasks cannot be completed.");
        }

        if (task.getStatus() == Status.COMPLETED) {
            throw new BusinessException("Task is already completed.");
        }

        task.setStatus(Status.COMPLETED);
    }

    @Transactional
    public void cancelTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found."));

        if (task.isCompleted()) {
            throw new BusinessException("Completed tasks cannot be cancelled.");
        }

        if (task.getStatus() == Status.CANCELLED) {
            throw new BusinessException("Task is already cancelled.");
        }

        task.setStatus(Status.CANCELLED);
    }
}