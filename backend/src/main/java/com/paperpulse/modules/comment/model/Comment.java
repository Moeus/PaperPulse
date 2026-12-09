package com.paperpulse.modules.comment.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("comments")
@CompoundIndex(name = "paper_created", def = "{'paperId':1,'createdAt':-1}")
public class Comment {
  @Id public String id;
  public String paperId;
  public String userId;
  public String parentId;
  public String content;
  public Instant createdAt = Instant.now();
}
