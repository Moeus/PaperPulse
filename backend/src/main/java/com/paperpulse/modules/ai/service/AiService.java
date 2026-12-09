package com.paperpulse.modules.ai.service;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.ai.dto.AiDtos;
import com.paperpulse.modules.ai.model.*;
import com.paperpulse.modules.ai.repository.*;
import com.paperpulse.modules.paper.dto.PaperDto;
import com.paperpulse.modules.paper.service.PaperService;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class AiService {
  private static final Logger log = LoggerFactory.getLogger(AiService.class);
  private final AiProvider provider;
  private final PaperService papers;
  private final AiTaskRepository tasks;
  private final AiOverviewRepository overviews;
  private final AiAnalysisRepository analyses;
  private final AiConversationRepository conversations;
  private final AiMessageRepository messages;
  private final StringRedisTemplate redis;
  private final Executor executor;
  private final CacheManager cache;

  public AiService(
      AiProvider provider,
      PaperService papers,
      AiTaskRepository tasks,
      AiOverviewRepository overviews,
      AiAnalysisRepository analyses,
      AiConversationRepository conversations,
      AiMessageRepository messages,
      StringRedisTemplate redis,
      @Qualifier("aiExecutor") Executor executor,
      CacheManager cache) {
    this.provider = provider;
    this.papers = papers;
    this.tasks = tasks;
    this.overviews = overviews;
    this.analyses = analyses;
    this.conversations = conversations;
    this.messages = messages;
    this.redis = redis;
    this.executor = executor;
    this.cache = cache;
  }

  @Cacheable(value = "aiResult", key = "#paperId + ':' + #type + ':' + #language")
  public AiDtos.Result result(String paperId, String type, String language) {
    papers.get(paperId);
    validate(type, language);
    return "overview".equals(type)
        ? overviews
            .findByPaperIdAndLanguage(paperId, language)
            .map(x -> new AiDtos.Result(x.paperId, x.language, x.source, x.content))
            .orElse(null)
        : analyses
            .findByPaperIdAndLanguage(paperId, language)
            .map(x -> new AiDtos.Result(x.paperId, x.language, x.source, x.content))
            .orElse(null);
  }

  public AiDtos.Task generate(String userId, String paperId, String type, String language) {
    PaperDto paper = papers.get(paperId);
    validate(type, language);
    if (!provider.available())
      throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "AI provider is not configured");
    var previous =
        tasks.findFirstByPaperIdAndTypeAndLanguageOrderByCreatedAtDesc(paperId, type, language);
    if (previous.isPresent() && List.of("PENDING", "PROCESSING").contains(previous.get().status))
      return AiDtos.Task.from(previous.get());
    String lockKey = "ai:generate:" + paperId + ":" + type + ":" + language;
    String owner = java.util.UUID.randomUUID().toString();
    if (!Boolean.TRUE.equals(
        redis.opsForValue().setIfAbsent(lockKey, owner, Duration.ofMinutes(3))))
      throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "AI generation is already in progress");
    try {
      rateLimit(userId);
    } catch (RuntimeException ex) {
      release(lockKey, owner);
      throw ex;
    }
    AiTask task = new AiTask();
    task.paperId = paperId;
    task.userId = userId;
    task.type = type;
    task.language = language;
    try {
      task = tasks.save(task);
    } catch (RuntimeException ex) {
      release(lockKey, owner);
      throw ex;
    }
    AiTask submitted = task;
    try {
      executor.execute(() -> run(submitted, paper, lockKey, owner));
    } catch (RuntimeException ex) {
      task.status = "FAILED";
      task.error = "AI task queue is full";
      tasks.save(task);
      release(lockKey, owner);
      throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, task.error);
    }
    return AiDtos.Task.from(task);
  }

  public AiDtos.Task task(String userId, String id) {
    AiTask task =
        tasks
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
    if (!task.userId.equals(userId)) throw new ApiException(HttpStatus.FORBIDDEN, "Not your task");
    return AiDtos.Task.from(task);
  }

  private void run(AiTask task, PaperDto paper, String lockKey, String owner) {
    task.status = "PROCESSING";
    task.updatedAt = Instant.now();
    tasks.save(task);
    try {
      String language = "zh".equals(task.language) ? "Chinese" : "English";
      String instruction =
          "overview".equals(task.type)
              ? "Write a concise academic paper overview with one-sentence summary, background,"
                  + " problem, method, contributions, results, and value."
              : "Write a structured critical analysis with research problem, methods, novelty,"
                  + " experimental evidence, limitations and future directions. Distinguish"
                  + " evidence from inference.";
      String answer =
          provider.complete(
              List.of(
                  new AiProvider.Message(
                      "system",
                      "You analyze academic papers. Respond in "
                          + language
                          + " as Markdown. Use ONLY the supplied abstract. State that the source is"
                          + " the abstract, not the full text. Do not invent results. "
                          + instruction),
                  new AiProvider.Message(
                      "user", "Title: " + paper.title() + "\nAbstract: " + paper.abstractText())));
      if ("overview".equals(task.type)) {
        AiOverview record =
            overviews
                .findByPaperIdAndLanguage(task.paperId, task.language)
                .orElseGet(AiOverview::new);
        record.paperId = task.paperId;
        record.language = task.language;
        record.content = answer;
        record.updatedAt = Instant.now();
        overviews.save(record);
      } else {
        AiAnalysis record =
            analyses
                .findByPaperIdAndLanguage(task.paperId, task.language)
                .orElseGet(AiAnalysis::new);
        record.paperId = task.paperId;
        record.language = task.language;
        record.content = answer;
        record.updatedAt = Instant.now();
        analyses.save(record);
      }
      cache.getCache("aiResult").evict(task.paperId + ":" + task.type + ":" + task.language);
      task.status = "SUCCESS";
      task.error = null;
    } catch (Exception ex) {
      log.warn("AI task {} failed: {}", task.id, ex.toString());
      task.status = "FAILED";
      task.error = ex.getMessage();
    }
    task.updatedAt = Instant.now();
    tasks.save(task);
    release(lockKey, owner);
  }

  private void release(String key, String owner) {
    try {
      redis.execute(
          new DefaultRedisScript<>(
              "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else"
                  + " return 0 end",
              Long.class),
          List.of(key),
          owner);
    } catch (Exception ex) {
      log.warn("AI lock release failed: {}", ex.toString());
    }
  }

  private void validate(String type, String language) {
    if (!List.of("overview", "analysis").contains(type) || !List.of("zh", "en").contains(language))
      throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid AI request");
  }

  private void rateLimit(String userId) {
    String key = "ai:quota:" + userId + ":" + java.time.LocalDate.now();
    Long count = redis.opsForValue().increment(key);
    if (count != null && count == 1) redis.expire(key, Duration.ofDays(1));
    if (count != null && count > 20)
      throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Daily AI limit reached");
  }

  public AiConversation conversation(String userId, String paperId) {
    papers.get(paperId);
    AiConversation c = new AiConversation();
    c.userId = userId;
    c.paperId = paperId;
    return conversations.save(c);
  }

  public List<AiMessage> history(String userId, String conversationId) {
    owned(userId, conversationId);
    return messages.findByConversationIdOrderByCreatedAtAsc(conversationId);
  }

  public SseEmitter ask(String userId, String conversationId, String question) {
    AiConversation c = owned(userId, conversationId);
    if (!provider.available())
      throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "AI provider is not configured");
    rateLimit(userId);
    PaperDto paper = papers.get(c.paperId);
    AiMessage q = new AiMessage();
    q.conversationId = c.id;
    q.role = "user";
    q.content = question.trim();
    messages.save(q);
    SseEmitter emitter = new SseEmitter(120000L);
    executor.execute(
        () -> {
          try {
            List<AiProvider.Message> context = new ArrayList<>();
            context.add(
                new AiProvider.Message(
                    "system",
                    "Answer only from this paper's title and abstract. If the abstract lacks"
                        + " evidence, say so. Never claim to have read full text. Title: "
                        + paper.title()
                        + " Abstract: "
                        + paper.abstractText()));
            var history = messages.findByConversationIdOrderByCreatedAtAsc(c.id);
            history.stream()
                .skip(Math.max(0, history.size() - 12))
                .forEach(m -> context.add(new AiProvider.Message(m.role, m.content)));
            String answer =
                provider.stream(
                    context,
                    delta -> {
                      try {
                        emitter.send(SseEmitter.event().name("delta").data(delta));
                      } catch (Exception ex) {
                        throw new RuntimeException(ex);
                      }
                    });
            AiMessage reply = new AiMessage();
            reply.conversationId = c.id;
            reply.role = "assistant";
            reply.content = answer;
            messages.save(reply);
            c.updatedAt = Instant.now();
            conversations.save(c);
            emitter.send(SseEmitter.event().name("done").data(""));
            emitter.complete();
          } catch (Exception ex) {
            try {
              emitter.send(SseEmitter.event().name("error").data("AI response failed"));
            } catch (Exception ignored) {
            }
            emitter.complete();
          }
        });
    return emitter;
  }

  private AiConversation owned(String userId, String id) {
    AiConversation c =
        conversations
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Conversation not found"));
    if (!c.userId.equals(userId))
      throw new ApiException(HttpStatus.FORBIDDEN, "Not your conversation");
    return c;
  }
}
