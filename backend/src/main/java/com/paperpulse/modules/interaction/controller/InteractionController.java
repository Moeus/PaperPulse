package com.paperpulse.modules.interaction.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.interaction.service.InteractionService;
import com.paperpulse.modules.paper.dto.PaperDto;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class InteractionController {
  private final InteractionService interactions;

  public InteractionController(InteractionService interactions) {
    this.interactions = interactions;
  }

  @PutMapping("/papers/{id}/like")
  public ApiResponse<Boolean> like(Authentication auth, @PathVariable String id) {
    interactions.like(auth.getName(), id);
    return ApiResponse.ok(true);
  }

  @DeleteMapping("/papers/{id}/like")
  public ApiResponse<Boolean> unlike(Authentication auth, @PathVariable String id) {
    interactions.unlike(auth.getName(), id);
    return ApiResponse.ok(false);
  }

  @PutMapping("/papers/{id}/bookmark")
  public ApiResponse<Boolean> bookmark(Authentication auth, @PathVariable String id) {
    interactions.bookmark(auth.getName(), id);
    return ApiResponse.ok(true);
  }

  @DeleteMapping("/papers/{id}/bookmark")
  public ApiResponse<Boolean> unbookmark(Authentication auth, @PathVariable String id) {
    interactions.unbookmark(auth.getName(), id);
    return ApiResponse.ok(false);
  }

  @GetMapping("/users/me/library")
  public ApiResponse<List<PaperDto>> library(
      Authentication auth, @RequestParam(defaultValue = "bookmarked") String type) {
    return ApiResponse.ok(interactions.library(auth.getName(), type));
  }
}
