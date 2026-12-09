package com.paperpulse.modules.notification.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("web_push_subscriptions")
public class WebPushSubscription {
  @Id public String id;
  public String userId;

  @Indexed(unique = true)
  public String endpoint;

  public String p256dh;
  public String auth;
  public Instant createdAt = Instant.now();
}
