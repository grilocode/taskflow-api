package com.grilo.taskflow.user.controller;

import com.grilo.taskflow.support.ControllerIntegrationTestSupport;
import com.grilo.taskflow.user.dtos.UserRequestDto;
import com.grilo.taskflow.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser
class UserControllerTest extends ControllerIntegrationTestSupport {

    @Test
    void shouldCreateUser() throws Exception {
        mockMvc.perform(body(post("/users"), new UserRequestDto("test", "test@example.com", "test-password")))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectInvalidUser() throws Exception {
        mockMvc.perform(body(post("/users"), new UserRequestDto("", "", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetExistingUser() throws Exception {
        User user = saveUser();
        mockMvc.perform(get("/users/{id}", user.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundForMissingUser() throws Exception {
        mockMvc.perform(get("/users/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateExistingUser() throws Exception {
        User user = saveUser();
        mockMvc.perform(body(put("/users/{id}", user.getId()), new UserRequestDto("updated", "updated@example.com", "test-password")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingUser() throws Exception {
        mockMvc.perform(body(put("/users/{id}", Long.MAX_VALUE), new UserRequestDto("updated", "updated@example.com", "test-password")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidUserUpdate() throws Exception {
        User user = saveUser();
        mockMvc.perform(body(put("/users/{id}", user.getId()), new UserRequestDto("", "", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteExistingUser() throws Exception {
        User user = saveUser();
        mockMvc.perform(delete("/users/{id}", user.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingUser() throws Exception {
        mockMvc.perform(delete("/users/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }
}