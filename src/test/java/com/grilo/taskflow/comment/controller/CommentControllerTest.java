package com.grilo.taskflow.comment.controller;

import com.grilo.taskflow.support.ControllerIntegrationTestSupport;
import com.grilo.taskflow.comment.dtos.CommentCreateRequestDto;
import com.grilo.taskflow.comment.dtos.CommentUpdateRequestDto;
import com.grilo.taskflow.comment.entity.Comment;
import com.grilo.taskflow.task.entity.Task;
import com.grilo.taskflow.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser
class CommentControllerTest extends ControllerIntegrationTestSupport {

    @Test
    void shouldCreateComment() throws Exception {
        User user = saveUser();
        Task task = saveTask(saveProject(user));
        mockMvc.perform(body(post("/comments"), new CommentCreateRequestDto("test", task.getId(), user.getId())))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectInvalidComment() throws Exception {
        mockMvc.perform(body(post("/comments"), new CommentCreateRequestDto("", null, null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetExistingComment() throws Exception {
        User user = saveUser();
        Comment comment = saveComment(user, saveTask(saveProject(user)));
        mockMvc.perform(get("/comments/{id}", comment.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundForMissingComment() throws Exception {
        mockMvc.perform(get("/comments/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateCommentWhenUserIsAuthor() throws Exception {
        User user = saveUser();
        Comment comment = saveComment(user, saveTask(saveProject(user)));
        mockMvc.perform(body(put("/users/{userId}/comments/{id}", user.getId(), comment.getId()), new CommentUpdateRequestDto("updated")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingComment() throws Exception {
        mockMvc.perform(body(put("/users/{userId}/comments/{id}", 1L, Long.MAX_VALUE), new CommentUpdateRequestDto("updated")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidCommentUpdate() throws Exception {
        User user = saveUser();
        Comment comment = saveComment(user, saveTask(saveProject(user)));
        mockMvc.perform(body(put("/users/{userId}/comments/{id}", user.getId(), comment.getId()), new CommentUpdateRequestDto("")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteExistingComment() throws Exception {
        User user = saveUser();
        Comment comment = saveComment(user, saveTask(saveProject(user)));
        mockMvc.perform(delete("/comments/{id}", comment.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingComment() throws Exception {
        mockMvc.perform(delete("/comments/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }
}
