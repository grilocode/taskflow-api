package com.grilo.taskflow.task.service;

import com.grilo.taskflow.enums.Priority;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldReturnTaskWhenTaskExists() {

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Task");
        task.setDescription("Description");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Optional<TaskResponseDto> result = taskService.getTaskById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("Task", result.get().title());
        assertEquals("Description", result.get().description());

        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenTaskDoesNotExist() {

        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<TaskResponseDto> result = taskService.getTaskById(1L);

        assertTrue(result.isEmpty());

        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldCreateTaskWhenProjectIsActive() {

        Project project = new Project();
        project.setId(1L);
        project.setArchived(false);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        TaskRequestDto request =
                new TaskRequestDto(
                        "Task",
                        "Description",
                        Priority.LOW,
                        LocalDateTime.now());

        Task task = new Task();
        task.setId(1L);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setStatus(Status.PENDING);
        task.setDueDate(request.dueDate());

        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponseDto result = taskService.saveTask(1L, request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(request.title(), result.title());
        assertEquals(request.description(), result.description());
        assertEquals(request.priority(), result.priority());
        assertEquals(request.dueDate(), result.dueDate());

        verify(projectRepository).findById(1L);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void shouldThrowExceptionWhenProjectDoesNotExist() {

        TaskRequestDto request =
                new TaskRequestDto(
                        "Task",
                        "Description",
                        Priority.LOW,
                        LocalDateTime.now());

        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.saveTask(1L, request));

        verify(projectRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldThrowExceptionWhenProjectIsArchived() {

        Project project = new Project();
        project.setId(1L);
        project.setArchived(true);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        TaskRequestDto request =
                new TaskRequestDto(
                        "Task",
                        "Description",
                        Priority.LOW,
                        LocalDateTime.now());

        assertThrows(ProjectArchivedException.class, () -> taskService.saveTask(1L, request));

        verify(projectRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldUpdateTaskWhenTaskExists() {

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Task");
        task.setDescription("Description");
        task.setPriority(Priority.LOW);

        TaskRequestDto request =
                new TaskRequestDto(
                        "Task Test",
                        "Description Test",
                        Priority.MEDIUM,
                        LocalDateTime.now());

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        TaskResponseDto result = taskService.updateTask(1L, request);

        assertEquals(1L, result.id());
        assertEquals(request.title(), result.title());
        assertEquals(request.description(), result.description());
        assertEquals(request.priority(), result.priority());
        assertEquals(request.dueDate(), result.dueDate());

        verify(taskRepository).findById(1L);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentTask() {

        TaskRequestDto request =
                new TaskRequestDto(
                        "Task Test",
                        "Description Test",
                        Priority.MEDIUM,
                        LocalDateTime.now());

        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.updateTask(1L, request));

        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldDeleteTaskWhenTaskExists() {

        when(taskRepository.existsById(1L)).thenReturn(true);

        taskService.deleteTask(1L);

        verify(taskRepository).existsById(1L);
        verify(taskRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentTask() {

        when(taskRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> taskService.deleteTask(1L));

        verify(taskRepository).existsById(1L);
        verify(taskRepository, never()).deleteById(1L);
    }

    @Test
    void shouldCompleteTaskWhenTaskIsPending() {

        Task task = new Task();
        task.setId(1L);
        task.setStatus(Status.PENDING);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.completeTask(1L);

        assertEquals(Status.COMPLETED, task.getStatus());

        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenCompletingCancelledTask() {

        Task task = new Task();
        task.setId(1L);
        task.setStatus(Status.CANCELLED);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThrows(BusinessException.class, () -> taskService.completeTask(1L));

        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldThrowExceptionWhenCompletingNonexistentTask() {

        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.completeTask(1L));

        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldCancelTaskWhenTaskIsPending() {

        Task task = new Task();
        task.setId(1L);
        task.setStatus(Status.PENDING);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.cancelTask(1L);

        assertEquals(Status.CANCELLED, task.getStatus());

        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenCancellingCompletedTask() {

        Task task = new Task();
        task.setId(1L);
        task.setStatus(Status.COMPLETED);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThrows(BusinessException.class, () -> taskService.cancelTask(1L));

        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldThrowExceptionWhenCancellingNonexistentTask() {

        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.cancelTask(1L));

        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldThrowExceptionWhenCompletingAlreadyCompletedTask() {

        Task task = new Task();
        task.setId(1L);
        task.setStatus(Status.COMPLETED);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThrows(BusinessException.class, () -> taskService.completeTask(1L));

        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldThrowExceptionWhenCancellingAlreadyCancelledTask() {

        Task task = new Task();
        task.setId(1L);
        task.setStatus(Status.CANCELLED);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertThrows(BusinessException.class, () -> taskService.cancelTask(1L));

        verify(taskRepository).findById(1L);
        verify(taskRepository, never()).save(any(Task.class));
    }
}