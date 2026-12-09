package com.paperpulse.modules.notification.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("notifications")
@CompoundIndexes({
  @CompoundIndex(name = "user_created", def = "{'userId':1,'createdAt':-1}"),
  @CompoundIndex(name = "user_read", def = "{'userId':1,'readAt':1}"),
  @CompoundIndex(
      name = "subscription_history",
      def = "{'userId':1,'subscriptionId':1,'createdAt':-1}")
})
public class Notification {
  @Id public String id;

  @Indexed(unique = true)
  public String eventId;

  public String userId;
  public String subscriptionId;
  public String paperId;
  public String type;
  public String title;
  public Instant createdAt = Instant.now();
  public Instant readAt;
}
