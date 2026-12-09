package com.paperpulse.modules.feed.service;

import com.paperpulse.modules.paper.service.PaperService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class FeedService {
  private static final Logger log = LoggerFactory.getLogger(FeedService.class);
  private final ArxivRssParser parser;
  private final PaperService papers;
  private final StringRedisTemplate redis;
  private final String categories;
  private final boolean enabled;
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

  public FeedService(
      ArxivRssParser parser,
      PaperService papers,
      StringRedisTemplate redis,
      @Value("${paperpulse.arxiv-categories}") String categories,
      @Value("${paperpulse.feed-enabled}") boolean enabled) {
    this.parser = parser;
    this.papers = papers;
    this.redis = redis;
    this.categories = categories;
    this.enabled = enabled;
  }

  @Scheduled(initialDelay = 15000, fixedDelay = 3600000)
  public void collect() {
    if (!enabled) return;
    String owner = UUID.randomUUID().toString();
    String key = "feed:collect:lock";
    try {
      if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(key, owner, Duration.ofMinutes(20))))
        return;
      for (String category :
          Arrays.stream(categories.split(","))
              .map(String::trim)
              .filter(s -> !s.isEmpty())
              .toList()) {
        try {
          var request =
              HttpRequest.newBuilder(URI.create("https://export.arxiv.org/rss/" + category))
                  .timeout(Duration.ofSeconds(20))
                  .header("User-Agent", "PaperPulse/0.1 academic reader")
                  .build();
          HttpResponse<java.io.InputStream> response = null;
          for (int attempt = 0; attempt < 2; attempt++) {
            response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() == 200) break;
            response.body().close();
            if (attempt == 0) Thread.sleep(1000);
          }
          if (response.statusCode() != 200)
            throw new IllegalStateException("RSS status " + response.statusCode());
          try (var body = response.body()) {
            var entries = parser.parse(body, category);
            entries.forEach(papers::upsert);
            log.info("Imported {} RSS entries for {}", entries.size(), category);
          }
        } catch (Exception ex) {
          log.warn("RSS import failed for {}: {}", category, ex.toString());
        }
      }
    } catch (Exception ex) {
      log.warn("RSS lock unavailable: {}", ex.toString());
    } finally {
      try {
        redis.execute(
            new DefaultRedisScript<>(
                "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1])"
                    + " else return 0 end",
                Long.class),
            List.of(key),
            owner);
      } catch (Exception ignored) {
      }
    }
  }
}
