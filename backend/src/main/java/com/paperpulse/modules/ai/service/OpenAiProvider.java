package com.paperpulse.modules.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OpenAiProvider implements AiProvider {
  private final ObjectMapper json;
  private final HttpClient client;
  private final String baseUrl;
  private final String apiKey;
  private final String model;

  public OpenAiProvider(
      ObjectMapper json,
      @Value("${paperpulse.ai.base-url}") String baseUrl,
      @Value("${paperpulse.ai.api-key}") String apiKey,
      @Value("${paperpulse.ai.model}") String model) {
    this.json = json;
    this.baseUrl = baseUrl.replaceAll("/+$", "");
    this.apiKey = apiKey;
    this.model = model;
    this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
  }

  @Override
  public boolean available() {
    return !apiKey.isBlank();
  }

  @Override
  public String complete(List<Message> messages) throws Exception {
    if (apiKey.isBlank()) throw new IllegalStateException("AI_API_KEY is not configured");
    String body =
        json.writeValueAsString(
            Map.of(
                "model",
                model,
                "messages",
                messages.stream()
                    .map(m -> Map.of("role", m.role(), "content", m.content()))
                    .toList(),
                "temperature",
                0.2));
    HttpRequest request =
        HttpRequest.newBuilder(URI.create(baseUrl + "/chat/completions"))
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(60))
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
    for (int attempt = 0; attempt < 2; attempt++) {
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() == 429 || response.statusCode() >= 500) {
        if (attempt == 0) {
          Thread.sleep(750);
          continue;
        }
      }
      if (response.statusCode() != 200)
        throw new IllegalStateException("AI provider returned HTTP " + response.statusCode());
      var node =
          json.readTree(response.body()).path("choices").path(0).path("message").path("content");
      if (node.isMissingNode() || node.asText().isBlank())
        throw new IllegalStateException("AI provider returned an empty response");
      return node.asText();
    }
    throw new IllegalStateException("AI provider unavailable");
  }

  @Override
  public String stream(List<Message> messages, Consumer<String> onDelta) throws Exception {
    if (!available()) throw new IllegalStateException("AI_API_KEY is not configured");
    String body =
        json.writeValueAsString(
            Map.of(
                "model",
                model,
                "messages",
                messages.stream()
                    .map(m -> Map.of("role", m.role(), "content", m.content()))
                    .toList(),
                "temperature",
                0.2,
                "stream",
                true));
    HttpRequest request =
        HttpRequest.newBuilder(URI.create(baseUrl + "/chat/completions"))
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(90))
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
    HttpResponse<java.io.InputStream> response =
        client.send(request, HttpResponse.BodyHandlers.ofInputStream());
    if (response.statusCode() != 200) {
      response.body().close();
      throw new IllegalStateException("AI provider returned HTTP " + response.statusCode());
    }
    StringBuilder answer = new StringBuilder();
    try (var reader =
        new java.io.BufferedReader(
            new java.io.InputStreamReader(
                response.body(), java.nio.charset.StandardCharsets.UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (!line.startsWith("data: ")) continue;
        String data = line.substring(6);
        if ("[DONE]".equals(data)) break;
        String delta =
            json.readTree(data).path("choices").path(0).path("delta").path("content").asText("");
        if (!delta.isEmpty()) {
          answer.append(delta);
          onDelta.accept(delta);
        }
      }
    }
    if (answer.isEmpty()) throw new IllegalStateException("AI provider returned an empty response");
    return answer.toString();
  }
}
