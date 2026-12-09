package com.paperpulse.modules.ai.repository;

import com.paperpulse.modules.ai.model.AiMessage;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AiMessageRepository extends MongoRepository<AiMessage, String> {
  List<AiMessage> findByConversationIdOrderByCreatedAtAsc(String conversationId);
}
