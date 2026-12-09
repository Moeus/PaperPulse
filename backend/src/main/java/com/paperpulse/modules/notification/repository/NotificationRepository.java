package com.paperpulse.modules.notification.repository;

import com.paperpulse.modules.notification.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificationRepository extends MongoRepository<Notification, String> {
  Page<Notification> findByUserId(String userId, Pageable pageable);

  long countByUserIdAndReadAtIsNull(String userId);

  java.util.List<Notification> findByUserIdAndReadAtIsNull(String userId);

  java.util.List<Notification> findByUserIdAndSubscriptionIdOrderByCreatedAtDesc(
      String userId, String subscriptionId);
}
