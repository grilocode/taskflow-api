package com.grilo.taskflow.comment.service;

import com.grilo.taskflow.comment.dtos.CommentCreateRequestDto;
import com.grilo.taskflow.comment.dtos.CommentResponseDto;
import com.grilo.taskflow.comment.dtos.CommentUpdateRequestDto;
import com.grilo.taskflow.comment.entity.Comment;
import com.grilo.taskflow.comment.repository.CommentRepository;
import com.grilo.taskflow.exception.ResourceNotFoundException;
import com.grilo.taskflow.task.entity.Task;
import com.grilo.taskflow.task.repository.TaskRepository;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CommentService commentService;

    @Test
    void shouldReturnCommentWhenIdExists() {

        Comment comment = new Comment();
        comment.setId(1L);
        comment.setContent("content");

        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        Optional<CommentResponseDto> result = commentService.getCommentById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().id());
        assertEquals("content", result.get().content());

        verify(commentRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenCommentDoesNotExist() {

        when(commentRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<CommentResponseDto> result = commentService.getCommentById(1L);

        assertTrue(result.isEmpty());

        verify(commentRepository).findById(1L);
    }

    @Test
    void shouldCreateCommentSuccessfully() {

        Task task = new Task();
        task.setId(1L);

        User user = new User();
        user.setId(1L);

        CommentCreateRequestDto request = new CommentCreateRequestDto("content", 1L, 1L);

        Comment savedComment = new Comment();
        savedComment.setId(1L);
        savedComment.setContent(request.content());
        savedComment.setUser(user);
        savedComment.setTask(task);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        when(commentRepository.save(any(Comment.class))).thenReturn(savedComment);

        CommentResponseDto result = commentService.createComment(request);

        assertEquals(1L, result.id());
        assertEquals("content", result.content());

        verify(taskRepository).findById(1L);
        verify(userRepository).findById(1L);
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void shouldThrowExceptionWhenTaskDoesNotExist() {

        CommentCreateRequestDto request = new CommentCreateRequestDto("content", 1L, 1L);

        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> commentService.createComment(request));

        verify(taskRepository).findById(1L);
        verify(userRepository, never()).findById(anyLong());
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        Task task = new Task();
        task.setId(1L);

        CommentCreateRequestDto request = new CommentCreateRequestDto("content", 1L, 1L);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> commentService.createComment(request));

        verify(taskRepository).findById(1L);
        verify(userRepository).findById(1L);
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void shouldUpdateCommentWhenUserIsOwner() {

        User user = new User();
        user.setId(1L);

        Comment comment = new Comment();
        comment.setId(1L);
        comment.setUser(user);

        CommentUpdateRequestDto request = new CommentUpdateRequestDto("content");

        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        CommentResponseDto result = commentService.updateComment(1L, 1L, request);

        assertEquals(1L, result.id());
        assertEquals("content", result.content());

        verify(commentRepository).findById(1L);
    }

    @Test
    void shouldThrowForbiddenWhenUserIsNotOwner() {

        User owner = new User();
        owner.setId(1L);

        Comment comment = new Comment();
        comment.setId(1L);
        comment.setUser(owner);

        CommentUpdateRequestDto request = new CommentUpdateRequestDto("content");

        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> commentService.updateComment(1L, 2L, request));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verify(commentRepository).findById(1L);
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingComment() {

        CommentUpdateRequestDto request = new CommentUpdateRequestDto("content");

        when(commentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> commentService.updateComment(1L, 1L, request));

        verify(commentRepository).findById(1L);
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void shouldDeleteCommentWhenIdExists() {

        when(commentRepository.existsById(1L)).thenReturn(true);

        commentService.deleteComment(1L);

        verify(commentRepository).existsById(1L);
        verify(commentRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingComment() {

        when(commentRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> commentService.deleteComment(1L));

        verify(commentRepository).existsById(1L);
        verify(commentRepository, never()).deleteById(1L);
    }
}