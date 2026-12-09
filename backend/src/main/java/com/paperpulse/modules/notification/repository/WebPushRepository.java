package com.paperpulse.modules.notification.repository;

import com.paperpulse.modules.notification.model.WebPushSubscription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WebPushRepository extends MongoRepository<WebPushSubscription, String> {
  List<WebPushSubscription> findByUserId(String userId);

  Optional<WebPushSubscription> findByEndpoint(String endpoint);
}
