package com.paperpulse.modules.ai.repository;

import com.paperpulse.modules.ai.model.AiOverview;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AiOverviewRepository extends MongoRepository<AiOverview, String> {
  Optional<AiOverview> findByPaperIdAndLanguage(String paperId, String language);
}
