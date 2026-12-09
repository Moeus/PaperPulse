package com.paperpulse.modules.subscription.dto;

import com.paperpulse.modules.subscription.model.Subscription;
import java.time.Instant;
import java.util.List;

public record SubscriptionDto(
    String id,
    String name,
    List<String> categories,
    List<String> keywords,
    String frequency,
    boolean enabled,
    Instant createdAt) {
  public static SubscriptionDto from(Subscription s) {
    return new SubscriptionDto(
        s.id, s.name, s.categories, s.keywords, s.frequency, s.enabled, s.createdAt);
  }
}
