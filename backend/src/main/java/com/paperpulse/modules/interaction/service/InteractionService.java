package com.paperpulse.modules.interaction.service;

import com.paperpulse.modules.interaction.model.PaperBookmark;
import com.paperpulse.modules.interaction.model.PaperLike;
import com.paperpulse.modules.interaction.repository.BookmarkRepository;
import com.paperpulse.modules.interaction.repository.LikeRepository;
import com.paperpulse.modules.paper.dto.PaperDto;
import com.paperpulse.modules.paper.service.PaperService;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class InteractionService {
  private final LikeRepository likes;
  private final BookmarkRepository bookmarks;
  private final PaperService papers;

  public InteractionService(
      LikeRepository likes, BookmarkRepository bookmarks, PaperService papers) {
    this.likes = likes;
    this.bookmarks = bookmarks;
    this.papers = papers;
  }

  public void like(String userId, String paperId) {
    papers.get(paperId);
    try {
      likes.save(new PaperLike(userId, paperId));
      papers.changeLikeCount(paperId, 1);
    } catch (DuplicateKeyException ignored) {
    }
  }

  public void unlike(String userId, String paperId) {
    if (likes.deleteByUserIdAndPaperId(userId, paperId) > 0) papers.changeLikeCount(paperId, -1);
  }

  public void bookmark(String userId, String paperId) {
    papers.get(paperId);
    try {
      bookmarks.save(new PaperBookmark(userId, paperId));
    } catch (DuplicateKeyException ignored) {
    }
  }

  public void unbookmark(String userId, String paperId) {
    bookmarks.deleteByUserIdAndPaperId(userId, paperId);
  }

  public List<PaperDto> library(String userId, String type) {
    List<String> ids =
        ("liked".equals(type)
                ? likes.findByUserIdOrderByCreatedAtDesc(userId).stream().map(x -> x.paperId)
                : bookmarks.findByUserIdOrderByCreatedAtDesc(userId).stream().map(x -> x.paperId))
            .limit(100)
            .toList();
    return papers.getMany(ids);
  }
}
