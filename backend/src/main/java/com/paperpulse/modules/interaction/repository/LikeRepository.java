package com.paperpulse.modules.interaction.repository;

import com.paperpulse.modules.interaction.model.PaperLike;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LikeRepository extends MongoRepository<PaperLike, String> {
  boolean existsByUserIdAndPaperId(String userId, String paperId);

  long deleteByUserIdAndPaperId(String userId, String paperId);

  List<PaperLike> findByUserIdOrderByCreatedAtDesc(String userId);
}
