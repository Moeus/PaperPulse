package com.paperpulse.modules.subscription.model;

import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("subscriptions")
@CompoundIndex(name = "user_enabled", def = "{'userId':1,'enabled':1}")
public class Subscription {
  @Id public String id;
  public String userId;
  public String name;
  public List<String> categories;
  public List<String> keywords;
  public String frequency;
  public boolean enabled = true;
  public Instant createdAt = Instant.now();
}
