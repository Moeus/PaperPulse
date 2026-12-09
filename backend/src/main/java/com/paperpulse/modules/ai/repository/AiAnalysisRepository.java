package com.paperpulse.modules.ai.repository;

import com.paperpulse.modules.ai.model.AiAnalysis;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AiAnalysisRepository extends MongoRepository<AiAnalysis, String> {
  Optional<AiAnalysis> findByPaperIdAndLanguage(String paperId, String language);
}
