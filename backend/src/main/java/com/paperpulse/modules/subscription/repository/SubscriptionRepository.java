package com.paperpulse.modules.subscription.repository;

import com.paperpulse.modules.subscription.model.Subscription;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubscriptionRepository extends MongoRepository<Subscription, String> {
  List<Subscription> findByUserIdOrderByCreatedAtDesc(String userId);

  List<Subscription> findByEnabledTrue();
}
