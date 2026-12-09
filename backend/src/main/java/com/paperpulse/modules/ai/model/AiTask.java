package com.paperpulse.modules.ai.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("ai_tasks")
@CompoundIndex(name = "task_lookup", def = "{'paperId':1,'type':1,'language':1,'createdAt':-1}")
public class AiTask {
  @Id public String id;
  public String paperId;
  public String userId;
  public String type;
  public String language;
  public String status = "PENDING";
  public String error;
  public Instant createdAt = Instant.now();
  public Instant updatedAt = Instant.now();
}
