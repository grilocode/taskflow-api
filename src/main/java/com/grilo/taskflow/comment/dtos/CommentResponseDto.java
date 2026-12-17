package com.grilo.taskflow.comment.dtos;

import com.grilo.taskflow.comment.entity.Comment;

public record CommentResponseDto(Long id, String content) {

    public CommentResponseDto(Comment comment){
        this(comment.getId(), comment.getContent());
    }
}
