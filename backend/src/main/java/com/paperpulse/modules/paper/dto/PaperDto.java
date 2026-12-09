package com.paperpulse.modules.paper.dto;

import com.paperpulse.modules.paper.model.Paper;
import java.time.Instant;
import java.util.List;

public record PaperDto(
    String id,
    String arxivId,
    String title,
    List<String> authors,
    String abstractText,
    List<String> categories,
    Instant publishedAt,
    Instant updatedAt,
    String arxivUrl,
    String pdfUrl,
    long likeCount,
    long commentCount)
    implements java.io.Serializable {
  public static PaperDto from(Paper p) {
    return new PaperDto(
        p.id,
        p.arxivId,
        p.title,
        p.authors,
        p.abstractText,
        p.categories,
        p.publishedAt,
        p.updatedAt,
        p.arxivUrl,
        p.pdfUrl,
        p.likeCount,
        p.commentCount);
  }
}
