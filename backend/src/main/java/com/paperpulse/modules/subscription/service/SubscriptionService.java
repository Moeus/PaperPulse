package com.paperpulse.modules.subscription.service;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.notification.dto.NotificationDto;
import com.paperpulse.modules.notification.service.NotificationService;
import com.paperpulse.modules.paper.dto.PaperDto;
import com.paperpulse.modules.paper.service.PaperService;
import com.paperpulse.modules.subscription.dto.SubscriptionInput;
import com.paperpulse.modules.subscription.model.Subscription;
import com.paperpulse.modules.subscription.repository.SubscriptionRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionService {
  private final SubscriptionRepository subscriptions;
  private final PaperService papers;
  private final NotificationService notifications;

  public SubscriptionService(
      SubscriptionRepository subscriptions,
      PaperService papers,
      NotificationService notifications) {
    this.subscriptions = subscriptions;
    this.papers = papers;
    this.notifications = notifications;
  }

  public List<Subscription> list(String userId) {
    return subscriptions.findByUserIdOrderByCreatedAtDesc(userId);
  }

  public Subscription create(String userId, SubscriptionInput input) {
    Subscription s = new Subscription();
    s.userId = userId;
    copy(s, input);
    return subscriptions.save(s);
  }

  public Subscription update(String userId, String id, SubscriptionInput input) {
    Subscription s = owned(userId, id);
    copy(s, input);
    return subscriptions.save(s);
  }

  public void delete(String userId, String id) {
    subscriptions.delete(owned(userId, id));
  }

  public List<PaperDto> matches(String userId, String id) {
    Subscription s = owned(userId, id);
    return papers.recent(Instant.now().minus(30, ChronoUnit.DAYS)).stream()
        .filter(p -> matches(s, p))
        .limit(100)
        .toList();
  }

  public List<PaperDto> recommendations(String userId) {
    List<Subscription> active = list(userId).stream().filter(s -> s.enabled).toList();
    if (active.isEmpty()) return List.of();
    return papers.recent(Instant.now().minus(30, ChronoUnit.DAYS)).stream()
        .filter(p -> active.stream().anyMatch(s -> matches(s, p)))
        .limit(100)
        .toList();
  }

  public List<NotificationDto> history(String userId, String id) {
    owned(userId, id);
    return notifications.history(userId, id).stream().map(NotificationDto::from).toList();
  }

  private Subscription owned(String userId, String id) {
    Subscription s =
        subscriptions
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subscription not found"));
    if (!s.userId.equals(userId))
      throw new ApiException(HttpStatus.FORBIDDEN, "Not your subscription");
    return s;
  }

  private void copy(Subscription s, SubscriptionInput input) {
    s.name = input.name().trim();
    s.categories =
        input.categories() == null
            ? List.of()
            : input.categories().stream()
                .map(String::trim)
                .filter(x -> !x.isEmpty())
                .distinct()
                .limit(20)
                .toList();
    s.keywords =
        input.keywords() == null
            ? List.of()
            : input.keywords().stream()
                .map(String::trim)
                .filter(x -> !x.isEmpty())
                .distinct()
                .limit(20)
                .toList();
    s.frequency = input.frequency() == null ? "DAILY" : input.frequency();
    if (!List.of("DAILY", "IMMEDIATE").contains(s.frequency))
      throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid notification frequency");
    s.enabled = input.enabled();
    if (s.categories.isEmpty() && s.keywords.isEmpty())
      throw new ApiException(HttpStatus.BAD_REQUEST, "Add a category or keyword");
  }

  private boolean matches(Subscription s, PaperDto p) {
    boolean category =
        s.categories.isEmpty() || p.categories().stream().anyMatch(s.categories::contains);
    String text = (p.title() + " " + p.abstractText()).toLowerCase();
    boolean keyword =
        s.keywords.isEmpty() || s.keywords.stream().anyMatch(x -> text.contains(x.toLowerCase()));
    return category && keyword;
  }

  @Scheduled(initialDelay = 60000, fixedDelay = 3600000)
  public void matchRecent() {
    List<PaperDto> recent = papers.recent(Instant.now().minus(2, ChronoUnit.DAYS));
    int hour = java.time.ZonedDateTime.now(java.time.ZoneOffset.UTC).getHour();
    for (Subscription s : subscriptions.findByEnabledTrue()) {
      if ("DAILY".equals(s.frequency) && hour != 8) continue;
      for (PaperDto p : recent) {
        if (matches(s, p)) notifications.paperMatch(s.userId, s.id, p.id(), "新论文：" + p.title());
      }
    }
  }
}
