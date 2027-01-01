package com.grilo.taskflow.task.controller;

import com.grilo.taskflow.support.ControllerIntegrationTestSupport;
import com.grilo.taskflow.enums.Priority;
import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.task.dtos.TaskRequestDto;
import com.grilo.taskflow.task.entity.Task;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser
class TaskControllerTest extends ControllerIntegrationTestSupport {

    @Test
    void shouldCreateTaskInActiveProject() throws Exception {
        Project project = saveProject(saveUser());
        mockMvc.perform(body(post("/projects/{id}/tasks", project.getId()), new TaskRequestDto("task", "description", Priority.LOW, null)))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectInvalidTask() throws Exception {
        Project project = saveProject(saveUser());
        mockMvc.perform(body(post("/projects/{id}/tasks", project.getId()), new TaskRequestDto("", "", null, null)))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shouldGetExistingTask() throws Exception {
        Task task = saveTask(saveProject(saveUser()));
        mockMvc.perform(get("/tasks/{id}", task.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundForMissingTask() throws Exception {
        mockMvc.perform(get("/tasks/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateExistingTask() throws Exception {
        Task task = saveTask(saveProject(saveUser()));
        mockMvc.perform(body(put("/tasks/{id}", task.getId()), new TaskRequestDto("updated", "description", Priority.HIGH, null)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingTask() throws Exception {
        mockMvc.perform(body(put("/tasks/{id}", Long.MAX_VALUE), new TaskRequestDto("updated", "description", Priority.HIGH, null)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidTaskUpdate() throws Exception {
        Task task = saveTask(saveProject(saveUser()));
        mockMvc.perform(body(put("/tasks/{id}", task.getId()), new TaskRequestDto("", "", null, null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteExistingTask() throws Exception {
        Task task = saveTask(saveProject(saveUser()));
        mockMvc.perform(delete("/tasks/{id}", task.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingTask() throws Exception {
        mockMvc.perform(delete("/tasks/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }
}
