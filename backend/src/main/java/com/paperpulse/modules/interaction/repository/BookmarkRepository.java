package com.paperpulse.modules.interaction.repository;

import com.paperpulse.modules.interaction.model.PaperBookmark;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BookmarkRepository extends MongoRepository<PaperBookmark, String> {
  boolean existsByUserIdAndPaperId(String userId, String paperId);

  void deleteByUserIdAndPaperId(String userId, String paperId);

  List<PaperBookmark> findByUserIdOrderByCreatedAtDesc(String userId);
}
