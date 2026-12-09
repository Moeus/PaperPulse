package com.paperpulse.modules.notification.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.notification.dto.NotificationDto;
import com.paperpulse.modules.notification.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
  private final NotificationService notifications;

  public NotificationController(NotificationService notifications) {
    this.notifications = notifications;
  }

  @GetMapping
  public ApiResponse<Page<NotificationDto>> list(
      Authentication auth, @RequestParam(defaultValue = "0") int page) {
    return ApiResponse.ok(notifications.list(auth.getName(), page).map(NotificationDto::from));
  }

  @GetMapping("/unread-count")
  public ApiResponse<Long> unread(Authentication auth) {
    return ApiResponse.ok(notifications.unread(auth.getName()));
  }

  @PutMapping("/{id}/read")
  public ApiResponse<Boolean> read(Authentication auth, @PathVariable String id) {
    notifications.read(auth.getName(), id);
    return ApiResponse.ok(true);
  }

  @PutMapping("/read-all")
  public ApiResponse<Boolean> readAll(Authentication auth) {
    notifications.readAll(auth.getName());
    return ApiResponse.ok(true);
  }
}
