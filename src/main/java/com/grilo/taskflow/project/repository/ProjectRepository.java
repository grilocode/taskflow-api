package com.grilo.taskflow.project.repository;

import com.grilo.taskflow.project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}
