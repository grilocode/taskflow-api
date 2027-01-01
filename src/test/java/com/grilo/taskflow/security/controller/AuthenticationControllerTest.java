package com.grilo.taskflow.security.controller;

import com.grilo.taskflow.support.ControllerIntegrationTestSupport;
import com.grilo.taskflow.security.dtos.LoginRequestDto;
import com.grilo.taskflow.security.dtos.RegisterRequestDto;
import com.grilo.taskflow.security.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthenticationControllerTest extends ControllerIntegrationTestSupport {

    @Autowired
    private AuthenticationService authenticationService;

    private void registerUser() {
        authenticationService.register(new RegisterRequestDto("test-user", "user@example.com", "test-password"));
    }

    @Test
    void shouldRegisterUser() throws Exception {
        mockMvc.perform(body(post("/auth/register"), new RegisterRequestDto("test-user", "user@example.com", "test-password")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectInvalidRegistration() throws Exception {
        mockMvc.perform(body(post("/auth/register"), new RegisterRequestDto("", "", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldLoginWithValidCredentials() throws Exception {
        registerUser();
        mockMvc.perform(body(post("/auth/login"), new LoginRequestDto("user@example.com", "test-password")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectIncorrectPassword() throws Exception {
        registerUser();
        mockMvc.perform(body(post("/auth/login"), new LoginRequestDto("user@example.com", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUnknownEmail() throws Exception {
        mockMvc.perform(body(post("/auth/login"), new LoginRequestDto("missing@example.com", "test-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidLogin() throws Exception {
        mockMvc.perform(body(post("/auth/login"), new LoginRequestDto("", "")))
                .andExpect(status().isBadRequest());
    }
}
