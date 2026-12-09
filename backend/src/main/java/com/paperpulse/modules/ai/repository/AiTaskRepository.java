package com.paperpulse.modules.ai.repository;

import com.paperpulse.modules.ai.model.AiTask;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AiTaskRepository extends MongoRepository<AiTask, String> {
  Optional<AiTask> findFirstByPaperIdAndTypeAndLanguageOrderByCreatedAtDesc(
      String paperId, String type, String language);
}
