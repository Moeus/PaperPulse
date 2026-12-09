package com.paperpulse.modules.notification.service;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.notification.model.Notification;
import com.paperpulse.modules.notification.repository.NotificationRepository;
import java.time.Instant;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
  private final NotificationRepository notifications;
  private final WebPushService push;

  public NotificationService(NotificationRepository notifications, WebPushService push) {
    this.notifications = notifications;
    this.push = push;
  }

  public void paperMatch(String userId, String subscriptionId, String paperId, String title) {
    Notification n = new Notification();
    n.eventId = "subscription:" + userId + ":" + subscriptionId + ":" + paperId;
    n.userId = userId;
    n.subscriptionId = subscriptionId;
    n.paperId = paperId;
    n.title = title;
    n.type = "NEW_PAPER";
    try {
      notifications.save(n);
      push.notifyUser(userId, title, paperId);
    } catch (DuplicateKeyException ignored) {
    }
  }

  public void commentReply(String recipientId, String commentId, String paperId) {
    Notification n = new Notification();
    n.eventId = "reply:" + recipientId + ":" + commentId;
    n.userId = recipientId;
    n.paperId = paperId;
    n.type = "COMMENT_REPLY";
    n.title = "你的论文评论收到新回复";
    try {
      notifications.save(n);
      push.notifyUser(recipientId, n.title, paperId);
    } catch (DuplicateKeyException ignored) {
    }
  }

  public java.util.List<Notification> history(String userId, String subscriptionId) {
    return notifications.findByUserIdAndSubscriptionIdOrderByCreatedAtDesc(userId, subscriptionId);
  }

  public Page<Notification> list(String userId, int page) {
    return notifications.findByUserId(
        userId, PageRequest.of(Math.max(0, page), 20, Sort.by(Sort.Direction.DESC, "createdAt")));
  }

  public long unread(String userId) {
    return notifications.countByUserIdAndReadAtIsNull(userId);
  }

  public void read(String userId, String id) {
    Notification n =
        notifications
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Notification not found"));
    if (!n.userId.equals(userId))
      throw new ApiException(HttpStatus.FORBIDDEN, "Not your notification");
    n.readAt = Instant.now();
    notifications.save(n);
  }

  public void readAll(String userId) {
    var unread = notifications.findByUserIdAndReadAtIsNull(userId);
    unread.forEach(n -> n.readAt = Instant.now());
    notifications.saveAll(unread);
  }
}
