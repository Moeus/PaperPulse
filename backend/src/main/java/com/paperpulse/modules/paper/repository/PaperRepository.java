package com.paperpulse.modules.paper.repository;

import com.paperpulse.modules.paper.model.Paper;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface PaperRepository extends MongoRepository<Paper, String> {
  Optional<Paper> findByArxivId(String arxivId);

  Page<Paper> findByCategoriesContaining(String category, Pageable pageable);

  @Query(
      "{'$or':[{'title':{'$regex':?0,'$options':'i'}},{'abstractText':{'$regex':?0,'$options':'i'}}]}")
  Page<Paper> search(String escapedQuery, Pageable pageable);

  @Query(
      "{'categories':?0,'$or':[{'title':{'$regex':?1,'$options':'i'}},{'abstractText':{'$regex':?1,'$options':'i'}}]}")
  Page<Paper> searchInCategory(String category, String escapedQuery, Pageable pageable);

  List<Paper> findByPublishedAtAfter(Instant since);

  Page<Paper> findByPublishedAtAfter(Instant since, Pageable pageable);

  Page<Paper> findByCategoriesContainingAndPublishedAtAfter(
      String category, Instant since, Pageable pageable);
}
