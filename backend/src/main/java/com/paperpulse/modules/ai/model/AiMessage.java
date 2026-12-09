package com.paperpulse.modules.ai.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("ai_messages")
@CompoundIndex(name = "conversation_created", def = "{'conversationId':1,'createdAt':1}")
public class AiMessage {
  @Id public String id;
  public String conversationId;
  public String role;
  public String content;
  public Instant createdAt = Instant.now();
}
