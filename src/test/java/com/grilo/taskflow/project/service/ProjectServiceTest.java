package com.grilo.taskflow.project.service;

import com.grilo.taskflow.exception.BusinessException;
import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.project.dtos.ProjectRequestDto;
import com.grilo.taskflow.project.dtos.ProjectResponseDto;
import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.project.repository.ProjectRepository;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void shouldFindProjectById() {

        Project project = new Project();
        project.setId(1L);
        project.setName("Project");
        project.setDescription("Description");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        Optional<ProjectResponseDto> result = projectService.getProjectById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("Project", result.get().name());
        assertEquals("Description", result.get().description());

        verify(projectRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenProjectDoesNotExist() {

        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<ProjectResponseDto> result = projectService.getProjectById(1L);

        assertTrue(result.isEmpty());

        verify(projectRepository).findById(1L);
    }

    @Test
    void shouldSaveProjectSuccessfully() {

        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        ProjectRequestDto requestDto = new ProjectRequestDto("Project", "Description");

        Project savedProject = new Project();
        savedProject.setId(1L);
        savedProject.setName("Project");
        savedProject.setDescription("Description");

        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        ProjectResponseDto result = projectService.saveProject(1L, requestDto);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Project", result.name());
        assertEquals("Description", result.description());

        verify(userRepository).findById(1L);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void shouldThrowExceptionWhenSavingProjectWithNonexistentUser() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ProjectRequestDto requestDto = new ProjectRequestDto("Project", "Description");

        assertThrows(ResourceNotFoundException.class, () -> projectService.saveProject(1L, requestDto));

        verify(userRepository).findById(1L);
        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void shouldUpdateProjectSuccessfully() {

        Project project = new Project();
        project.setId(1L);
        project.setName("Old name");
        project.setDescription("Old description");

        ProjectRequestDto requestDto = new ProjectRequestDto("Project", "Description");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponseDto result = projectService.updateProject(1L, requestDto);

        assertEquals(1L, result.id());
        assertEquals("Project", result.name());
        assertEquals("Description", result.description());

        verify(projectRepository).findById(1L);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentProject() {

        ProjectRequestDto requestDto = new ProjectRequestDto("Project", "Description");

        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.updateProject(1L, requestDto));

        verify(projectRepository).findById(1L);
        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void shouldDeleteProjectSuccessfully() {

        when(projectRepository.existsById(1L)).thenReturn(true);

        projectService.deleteProject(1L);

        verify(projectRepository).existsById(1L);
        verify(projectRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentProject() {

        when(projectRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> projectService.deleteProject(1L));

        verify(projectRepository).existsById(1L);
        verify(projectRepository, never()).deleteById(1L);
    }

    @Test
    void shouldArchiveActiveProjectSuccessfully() {

        Project project = new Project();
        project.setId(1L);
        project.setName("Project");
        project.setDescription("Description");
        project.setArchived(false);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        projectService.archiveProject(1L);

        assertTrue(project.isArchived());

        verify(projectRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenArchivingAlreadyArchivedProject() {

        Project project = new Project();
        project.setId(1L);
        project.setName("Project");
        project.setDescription("Description");
        project.setArchived(true);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(BusinessException.class, () -> projectService.archiveProject(1L));

        verify(projectRepository).findById(1L);
        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void shouldThrowExceptionWhenArchivingNonexistentProject() {

        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.archiveProject(1L));

        verify(projectRepository).findById(1L);
        verify(projectRepository, never()).save(any(Project.class));
    }
}