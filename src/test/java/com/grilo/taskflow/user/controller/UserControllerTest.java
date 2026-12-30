package com.grilo.taskflow.user.controller;

import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest
@Transactional
@WithMockUser
class UserControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        mockMvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void shouldGetExistingUser() throws Exception {
        User user = saveTestUser();

        mockMvc.perform(get("/users/{id}", user.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        mockMvc.perform(get("/users/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateUser() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "test",
                                    "email": "test@example.com",
                                    "password": "123456"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturnBadRequestForInvalidUser() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "email": "",
                                    "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateExistingUser() throws Exception {
        User user = saveTestUser();

        mockMvc.perform(put("/users/{id}", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "test",
                                    "email": "test@example.com",
                                    "password": "123456"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingUser() throws Exception {
        mockMvc.perform(put("/users/{id}", Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "test",
                                    "email": "test@example.com",
                                    "password": "123456"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteExistingUser() throws Exception {
        User user = saveTestUser();

        mockMvc.perform(delete("/users/{id}", user.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingUser() throws Exception {
        mockMvc.perform(delete("/users/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    private User saveTestUser() {
        User user = new User();
        user.setName("user");
        user.setEmail("user@example.com");
        user.setPassword("user-password");

        return userRepository.save(user);
    }
}
