package com.grilo.taskflow.comment.controller;

import com.grilo.taskflow.comment.dtos.CommentResponseDto;
import com.grilo.taskflow.comment.dtos.CommentUpdateRequestDto;
import com.grilo.taskflow.comment.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/users/{userId}/comments/{commentId}")
public class UserCommentController {

    private final CommentService commentService;

    public UserCommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PutMapping
    public ResponseEntity<CommentResponseDto> updateComment(
            @PathVariable Long userId,
            @PathVariable Long commentId,
            @RequestBody @Valid CommentUpdateRequestDto commentRequestDto) {
        return ResponseEntity.ok(commentService.updateComment(commentId, userId, commentRequestDto));
    }
}
