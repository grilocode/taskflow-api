package com.grilo.taskflow.comment.repository;

import com.grilo.taskflow.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}
