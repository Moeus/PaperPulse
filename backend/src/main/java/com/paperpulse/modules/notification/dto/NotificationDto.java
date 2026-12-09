package com.paperpulse.modules.notification.dto;

import com.paperpulse.modules.notification.model.Notification;
import java.time.Instant;

public record NotificationDto(
    String id, String type, String title, String paperId, Instant createdAt, Instant readAt) {
  public static NotificationDto from(Notification n) {
    return new NotificationDto(n.id, n.type, n.title, n.paperId, n.createdAt, n.readAt);
  }
}
