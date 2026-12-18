package com.grilo.taskflow.project.service;

import com.grilo.taskflow.exception.BusinessException;
import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.project.dtos.ProjectRequestDto;
import com.grilo.taskflow.project.dtos.ProjectResponseDto;
import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.project.repository.ProjectRepository;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Optional<ProjectResponseDto> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(ProjectResponseDto::new);
    }

    @Transactional
    public ProjectResponseDto saveProject(Long userId, ProjectRequestDto projectRequestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Project project = new Project();

        project.setName(projectRequestDto.name());
        project.setDescription(projectRequestDto.description());
        project.setUser(user);

        return new ProjectResponseDto(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponseDto updateProject(Long projectId, ProjectRequestDto projectRequestDto) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        project.setName(projectRequestDto.name());
        project.setDescription(projectRequestDto.description());

        return new ProjectResponseDto(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found.");
        }

        projectRepository.deleteById(projectId);
    }

    @Transactional
    public void archiveProject(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (project.isArchived()) {
            throw new BusinessException("Project is already archived.");
        }

        project.setArchived(true);
    }
}