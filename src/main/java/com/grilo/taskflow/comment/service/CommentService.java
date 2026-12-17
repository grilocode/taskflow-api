package com.grilo.taskflow.comment.service;

import com.grilo.taskflow.comment.dtos.CommentCreateRequestDto;
import com.grilo.taskflow.comment.dtos.CommentResponseDto;
import com.grilo.taskflow.comment.dtos.CommentUpdateRequestDto;
import com.grilo.taskflow.comment.entity.Comment;
import com.grilo.taskflow.comment.exception.CommentNotFoundException;
import com.grilo.taskflow.comment.repository.CommentRepository;
import com.grilo.taskflow.task.entity.Task;
import com.grilo.taskflow.task.exception.TaskNotFoundException;
import com.grilo.taskflow.task.repository.TaskRepository;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.exception.UserNotFoundException;
import com.grilo.taskflow.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.Optional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, TaskRepository taskRepository, UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Optional<CommentResponseDto> getCommentById(Long id) {
        return commentRepository.findById(id)
                .map(CommentResponseDto::new);
    }

    @Transactional
    public CommentResponseDto createComment(CommentCreateRequestDto commentRequestDto) {
        Task task = taskRepository.findById(commentRequestDto.taskId())
                .orElseThrow(() -> new TaskNotFoundException("Task not found."));
        User user = userRepository.findById(commentRequestDto.userId())
                .orElseThrow(() -> new UserNotFoundException("User not found."));

        Comment comment = new Comment();
        comment.setContent(commentRequestDto.content());
        comment.setTask(task);
        comment.setUser(user);

        return new CommentResponseDto(commentRepository.save(comment));
    }

    @Transactional
    public CommentResponseDto updateComment(Long commentId, Long userId, CommentUpdateRequestDto commentRequestDto) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException("Comment not found."));

        if (!Objects.equals(comment.getUser().getId(), userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot edit this comment.");
        }

        comment.setContent(commentRequestDto.content());

        return new CommentResponseDto(comment);
    }

    @Transactional
    public void deleteComment(Long id) {
        if (!commentRepository.existsById(id)) {
            throw new CommentNotFoundException("Comment not found.");
        }

        commentRepository.deleteById(id);
    }
}
