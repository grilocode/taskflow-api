package com.grilo.taskflow.project.service;

import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.project.exception.ProjectNotFoundException;
import com.grilo.taskflow.project.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    @Transactional
    public Project saveProject(Project project) {
        return projectRepository.save(project);
    }

    @Transactional
    public Project updateProject(Long id, Project project) {
        Project existingProject = getProjectById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found."));

        existingProject.setName(project.getName());
        existingProject.setDescription(project.getDescription());

        return existingProject;
    }

    @Transactional
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ProjectNotFoundException("Project not found.");
        }

        projectRepository.deleteById(id);
    }
}