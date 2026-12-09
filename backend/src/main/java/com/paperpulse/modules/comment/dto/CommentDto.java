package com.paperpulse.modules.comment.dto;

import com.paperpulse.modules.comment.model.Comment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CommentDto(
    String id, String paperId, String userId, String parentId, String content, Instant createdAt) {
  public static CommentDto from(Comment c) {
    return new CommentDto(c.id, c.paperId, c.userId, c.parentId, c.content, c.createdAt);
  }

  public record Create(@NotBlank @Size(max = 2000) String content, String parentId) {}
}
