package com.paperpulse.modules.paper.model;

import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("papers")
@CompoundIndex(name = "published_category", def = "{'categories': 1, 'publishedAt': -1}")
public class Paper {
  @Id public String id;

  @Indexed(unique = true)
  public String arxivId;

  @Indexed public String title;
  public List<String> authors;
  public String abstractText;
  public List<String> categories;
  @Indexed public Instant publishedAt;
  public Instant updatedAt;
  public String arxivUrl;
  public String pdfUrl;
  public long likeCount;
  public long commentCount;
}
