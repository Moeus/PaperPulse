package com.paperpulse.modules.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.notification.dto.PushInput;
import com.paperpulse.modules.notification.model.WebPushSubscription;
import com.paperpulse.modules.notification.repository.WebPushRepository;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.Executor;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class WebPushService {
  private static final Logger log = LoggerFactory.getLogger(WebPushService.class);
  private final WebPushRepository subscriptions;
  private final ObjectMapper json;
  private final Executor executor;
  private final String publicKey;
  private final String privateKey;
  private final String subject;

  public WebPushService(
      WebPushRepository subscriptions,
      ObjectMapper json,
      @Qualifier("aiExecutor") Executor executor,
      @Value("${paperpulse.push.public-key}") String publicKey,
      @Value("${paperpulse.push.private-key}") String privateKey,
      @Value("${paperpulse.push.subject}") String subject) {
    this.subscriptions = subscriptions;
    this.json = json;
    this.executor = executor;
    this.publicKey = publicKey;
    this.privateKey = privateKey;
    this.subject = subject;
  }

  public String publicKey() {
    return publicKey;
  }

  public void subscribe(String userId, PushInput input) {
    if (publicKey.isBlank() || privateKey.isBlank())
      throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Web Push is not configured");
    if (!safeEndpoint(input.endpoint()))
      throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported push endpoint");
    WebPushSubscription existing =
        subscriptions.findByEndpoint(input.endpoint()).orElseGet(WebPushSubscription::new);
    if (existing.userId != null && !existing.userId.equals(userId))
      throw new ApiException(HttpStatus.CONFLICT, "Endpoint belongs to another user");
    existing.userId = userId;
    existing.endpoint = input.endpoint();
    existing.p256dh = input.p256dh();
    existing.auth = input.auth();
    subscriptions.save(existing);
  }

  public void unsubscribe(String userId, String endpoint) {
    subscriptions
        .findByEndpoint(endpoint)
        .ifPresent(
            s -> {
              if (s.userId.equals(userId)) subscriptions.delete(s);
            });
  }

  public void notifyUser(String userId, String title, String paperId) {
    if (publicKey.isBlank() || privateKey.isBlank()) return;
    try {
      for (WebPushSubscription s : subscriptions.findByUserId(userId)) {
        executor.execute(() -> send(s, title, paperId));
      }
    } catch (RuntimeException ex) {
      log.warn("Push dispatch failed for user {}: {}", userId, ex.toString());
    }
  }

  private void send(WebPushSubscription s, String title, String paperId) {
    try {
      String payload = json.writeValueAsString(Map.of("title", title, "url", "/papers/" + paperId));
      PushService push = new PushService(publicKey, privateKey, subject);
      var response = push.send(new Notification(s.endpoint, s.p256dh, s.auth, payload));
      int status = response.getStatusLine().getStatusCode();
      if (status == 404 || status == 410) subscriptions.delete(s);
      else if (status >= 300) log.warn("Push failed with HTTP {}", status);
    } catch (Exception ex) {
      log.warn("Push delivery failed: {}", ex.toString());
    }
  }

  private boolean safeEndpoint(String endpoint) {
    try {
      URI uri = URI.create(endpoint);
      String host = uri.getHost();
      return "https".equals(uri.getScheme())
          && host != null
          && (host.equals("fcm.googleapis.com")
              || host.equals("web.push.apple.com")
              || host.endsWith(".push.services.mozilla.com"));
    } catch (Exception ex) {
      return false;
    }
  }
}
