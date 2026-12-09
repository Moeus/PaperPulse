package com.paperpulse.modules.subscription.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.notification.dto.NotificationDto;
import com.paperpulse.modules.paper.dto.PaperDto;
import com.paperpulse.modules.subscription.dto.SubscriptionDto;
import com.paperpulse.modules.subscription.dto.SubscriptionInput;
import com.paperpulse.modules.subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subscriptions")
public class SubscriptionController {
  private final SubscriptionService subscriptions;

  public SubscriptionController(SubscriptionService subscriptions) {
    this.subscriptions = subscriptions;
  }

  @GetMapping
  public ApiResponse<List<SubscriptionDto>> list(Authentication auth) {
    return ApiResponse.ok(
        subscriptions.list(auth.getName()).stream().map(SubscriptionDto::from).toList());
  }

  @GetMapping("/recommendations")
  public ApiResponse<List<PaperDto>> recommendations(Authentication auth) {
    return ApiResponse.ok(subscriptions.recommendations(auth.getName()));
  }

  @PostMapping
  public ApiResponse<SubscriptionDto> create(
      Authentication auth, @Valid @RequestBody SubscriptionInput input) {
    return ApiResponse.ok(SubscriptionDto.from(subscriptions.create(auth.getName(), input)));
  }

  @PutMapping("/{id}")
  public ApiResponse<SubscriptionDto> update(
      Authentication auth, @PathVariable String id, @Valid @RequestBody SubscriptionInput input) {
    return ApiResponse.ok(SubscriptionDto.from(subscriptions.update(auth.getName(), id, input)));
  }

  @DeleteMapping("/{id}")
  public ApiResponse<Boolean> delete(Authentication auth, @PathVariable String id) {
    subscriptions.delete(auth.getName(), id);
    return ApiResponse.ok(true);
  }

  @GetMapping("/{id}/papers")
  public ApiResponse<List<PaperDto>> matches(Authentication auth, @PathVariable String id) {
    return ApiResponse.ok(subscriptions.matches(auth.getName(), id));
  }

  @GetMapping("/{id}/history")
  public ApiResponse<List<NotificationDto>> history(Authentication auth, @PathVariable String id) {
    return ApiResponse.ok(subscriptions.history(auth.getName(), id));
  }
}
