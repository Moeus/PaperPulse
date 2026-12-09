package com.paperpulse.modules.paper.service;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.paper.dto.PaperDto;
import com.paperpulse.modules.paper.model.Paper;
import com.paperpulse.modules.paper.repository.PaperRepository;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PaperService {
  private final PaperRepository papers;
  private final MongoTemplate mongo;
  private final CacheManager cache;
  private final List<String> configuredCategories;

  public PaperService(
      PaperRepository papers,
      MongoTemplate mongo,
      CacheManager cache,
      @Value("${paperpulse.arxiv-categories}") String categories) {
    this.papers = papers;
    this.mongo = mongo;
    this.cache = cache;
    this.configuredCategories =
        java.util.Arrays.stream(categories.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toList();
  }

  @Cacheable(value = "paperDetail", key = "#id")
  public PaperDto get(String id) {
    return PaperDto.from(
        papers
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Paper not found")));
  }

  @Cacheable(
      value = "paperList",
      key = "#tab + ':' + #category + ':' + #q + ':' + #page + ':' + #size")
  public Page<PaperDto> list(String tab, String category, String q, int page, int size) {
    if (page < 0 || size < 1 || size > 50)
      throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid pagination");
    Sort sort =
        "trending".equalsIgnoreCase(tab)
            ? Sort.by(Sort.Direction.DESC, "likeCount", "publishedAt")
            : Sort.by(Sort.Direction.DESC, "publishedAt");
    var pageable = PageRequest.of(page, size, sort);
    if (q != null && !q.isBlank())
      return (category != null && !category.isBlank()
              ? papers.searchInCategory(category, Pattern.quote(q.trim()), pageable)
              : papers.search(Pattern.quote(q.trim()), pageable))
          .map(PaperDto::from);
    if (category != null && !category.isBlank())
      return ("trending".equalsIgnoreCase(tab)
              ? papers.findByCategoriesContainingAndPublishedAtAfter(
                  category, Instant.now().minus(java.time.Duration.ofDays(30)), pageable)
              : papers.findByCategoriesContaining(category, pageable))
          .map(PaperDto::from);
    return ("trending".equalsIgnoreCase(tab)
            ? papers.findByPublishedAtAfter(
                Instant.now().minus(java.time.Duration.ofDays(30)), pageable)
            : papers.findAll(pageable))
        .map(PaperDto::from);
  }

  public List<String> categories() {
    return configuredCategories;
  }

  public List<PaperDto> recent(Instant since) {
    return papers.findByPublishedAtAfter(since).stream().map(PaperDto::from).toList();
  }

  public List<PaperDto> getMany(List<String> ids) {
    var byId = new java.util.HashMap<String, PaperDto>();
    papers.findAllById(ids).forEach(p -> byId.put(p.id, PaperDto.from(p)));
    return ids.stream().map(byId::get).filter(java.util.Objects::nonNull).toList();
  }

  @CacheEvict(value = "paperList", allEntries = true)
  public void upsert(Paper incoming) {
    Paper existing = papers.findByArxivId(incoming.arxivId).orElse(null);
    if (existing != null) {
      var mergedCategories =
          java.util.stream.Stream.concat(existing.categories.stream(), incoming.categories.stream())
              .distinct()
              .toList();
      if (existing.updatedAt != null
          && incoming.updatedAt != null
          && !incoming.updatedAt.isAfter(existing.updatedAt)) {
        if (!mergedCategories.equals(existing.categories)) {
          existing.categories = mergedCategories;
          papers.save(existing);
          evictPaper(existing.id);
        }
        return;
      }
      incoming.id = existing.id;
      incoming.likeCount = existing.likeCount;
      incoming.commentCount = existing.commentCount;
      incoming.categories = mergedCategories;
    }
    papers.save(incoming);
    evictPaper(incoming.id);
  }

  public void changeLikeCount(String id, long delta) {
    if (!papers.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Paper not found");
    mongo.updateFirst(
        Query.query(Criteria.where("id").is(id)),
        new Update().inc("likeCount", delta),
        Paper.class);
    evictPaper(id);
    cache.getCache("paperList").clear();
  }

  public void changeCommentCount(String id, long delta) {
    mongo.updateFirst(
        Query.query(Criteria.where("id").is(id)),
        new Update().inc("commentCount", delta),
        Paper.class);
    evictPaper(id);
    cache.getCache("paperList").clear();
  }

  private void evictPaper(String id) {
    if (id != null) cache.getCache("paperDetail").evict(id);
  }
}
