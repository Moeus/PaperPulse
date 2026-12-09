package com.paperpulse.modules.ai.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("ai_overviews")
@CompoundIndex(name = "paper_language_unique", def = "{'paperId':1,'language':1}", unique = true)
public class AiOverview {
  @Id public String id;
  public String paperId;
  public String language;
  public String source = "ABSTRACT";
  public String content;
  public Instant updatedAt = Instant.now();
}
