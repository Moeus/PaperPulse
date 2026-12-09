package com.paperpulse.modules.paper.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.paperpulse.modules.paper.model.Paper;
import com.paperpulse.modules.paper.repository.PaperRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.mongodb.core.MongoTemplate;

class PaperServiceTest {
  @Test
  void duplicateRssEntryAddsCategoryWithoutResettingCounts() {
    PaperRepository repository = mock(PaperRepository.class);
    CacheManager manager = mock(CacheManager.class);
    Cache cache = mock(Cache.class);
    when(manager.getCache("paperDetail")).thenReturn(cache);
    Paper existing = new Paper();
    existing.id = "p1";
    existing.arxivId = "2512.12345";
    existing.categories = List.of("cs.AI");
    existing.likeCount = 12;
    existing.updatedAt = Instant.parse("2025-12-09T00:00:00Z");
    Paper incoming = new Paper();
    incoming.arxivId = existing.arxivId;
    incoming.categories = List.of("cs.LG");
    incoming.updatedAt = existing.updatedAt;
    when(repository.findByArxivId(existing.arxivId)).thenReturn(Optional.of(existing));
    new PaperService(repository, mock(MongoTemplate.class), manager, "cs.AI,cs.LG")
        .upsert(incoming);
    assertEquals(List.of("cs.AI", "cs.LG"), existing.categories);
    assertEquals(12, existing.likeCount);
    verify(repository).save(existing);
  }
}
