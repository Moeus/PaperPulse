package com.paperpulse.modules.ai.repository;

import com.paperpulse.modules.ai.model.AiConversation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AiConversationRepository extends MongoRepository<AiConversation, String> {}
