package com.grilo.taskflow.project.controller;

import com.grilo.taskflow.support.ControllerIntegrationTestSupport;
import com.grilo.taskflow.project.dtos.ProjectRequestDto;
import com.grilo.taskflow.project.entity.Project;
import com.grilo.taskflow.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser
class ProjectControllerTest extends ControllerIntegrationTestSupport {

    @Test
    void shouldCreateProjectForExistingUser() throws Exception {
        User user = saveUser();
        mockMvc.perform(body(post("/users/{id}/projects", user.getId()), new ProjectRequestDto("project", "description")))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectInvalidProject() throws Exception {
        User user = saveUser();
        mockMvc.perform(body(post("/users/{id}/projects", user.getId()), new ProjectRequestDto("", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetExistingProject() throws Exception {
        Project project = saveProject(saveUser());
        mockMvc.perform(get("/projects/{id}", project.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundForMissingProject() throws Exception {
        mockMvc.perform(get("/projects/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateExistingProject() throws Exception {
        Project project = saveProject(saveUser());
        mockMvc.perform(body(put("/projects/{id}", project.getId()), new ProjectRequestDto("updated", "updated-description")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingProject() throws Exception {
        mockMvc.perform(body(put("/projects/{id}", Long.MAX_VALUE), new ProjectRequestDto("updated", "description")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidProjectUpdate() throws Exception {
        Project project = saveProject(saveUser());
        mockMvc.perform(body(put("/projects/{id}", project.getId()), new ProjectRequestDto("", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteExistingProject() throws Exception {
        Project project = saveProject(saveUser());
        mockMvc.perform(delete("/projects/{id}", project.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingProject() throws Exception {
        mockMvc.perform(delete("/projects/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }
}
