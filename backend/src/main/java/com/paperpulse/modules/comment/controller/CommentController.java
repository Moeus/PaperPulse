package com.paperpulse.modules.comment.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.comment.dto.CommentDto;
import com.paperpulse.modules.comment.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CommentController {
  private final CommentService comments;

  public CommentController(CommentService comments) {
    this.comments = comments;
  }

  @GetMapping("/papers/{id}/comments")
  public ApiResponse<Page<CommentDto>> list(
      @PathVariable String id, @RequestParam(defaultValue = "0") int page) {
    return ApiResponse.ok(comments.list(id, page));
  }

  @PostMapping("/papers/{id}/comments")
  public ApiResponse<CommentDto> create(
      Authentication auth, @PathVariable String id, @Valid @RequestBody CommentDto.Create input) {
    return ApiResponse.ok(comments.create(auth.getName(), id, input));
  }

  @DeleteMapping("/comments/{id}")
  public ApiResponse<Boolean> delete(Authentication auth, @PathVariable String id) {
    comments.delete(auth.getName(), id);
    return ApiResponse.ok(true);
  }
}
