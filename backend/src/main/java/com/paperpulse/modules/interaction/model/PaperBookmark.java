package com.paperpulse.modules.interaction.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("paper_bookmarks")
@CompoundIndex(name = "user_paper_unique", def = "{'userId':1,'paperId':1}", unique = true)
public class PaperBookmark {
  @Id public String id;
  public String userId;
  public String paperId;
  public Instant createdAt = Instant.now();

  public PaperBookmark(String userId, String paperId) {
    this.userId = userId;
    this.paperId = paperId;
  }
}
