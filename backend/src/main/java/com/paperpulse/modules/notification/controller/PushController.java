package com.paperpulse.modules.notification.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.notification.dto.PushInput;
import com.paperpulse.modules.notification.service.WebPushService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/push-subscriptions")
public class PushController {
  private final WebPushService push;

  public PushController(WebPushService push) {
    this.push = push;
  }

  @GetMapping("/public-key")
  public ApiResponse<String> publicKey() {
    return ApiResponse.ok(push.publicKey());
  }

  @PostMapping
  public ApiResponse<Boolean> subscribe(Authentication auth, @Valid @RequestBody PushInput input) {
    push.subscribe(auth.getName(), input);
    return ApiResponse.ok(true);
  }

  @DeleteMapping
  public ApiResponse<Boolean> unsubscribe(Authentication auth, @RequestBody String endpoint) {
    push.unsubscribe(auth.getName(), endpoint);
    return ApiResponse.ok(true);
  }
}
