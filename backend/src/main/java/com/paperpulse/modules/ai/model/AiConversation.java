package com.paperpulse.modules.ai.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("ai_conversations")
@CompoundIndex(name = "owner_paper_updated", def = "{'userId':1,'paperId':1,'updatedAt':-1}")
public class AiConversation {
  @Id public String id;
  public String userId;
  public String paperId;
  public Instant createdAt = Instant.now();
  public Instant updatedAt = Instant.now();
}
