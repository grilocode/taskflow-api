package com.grilo.taskflow.task.repository;

import com.grilo.taskflow.task.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
