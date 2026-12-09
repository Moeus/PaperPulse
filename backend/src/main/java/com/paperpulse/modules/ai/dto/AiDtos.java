package com.paperpulse.modules.ai.dto;

import com.paperpulse.modules.ai.model.AiMessage;
import com.paperpulse.modules.ai.model.AiTask;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class AiDtos {
  private AiDtos() {}

  public record Result(String paperId, String language, String source, String content)
      implements java.io.Serializable {}

  public record Task(String id, String status, String error) {
    public static Task from(AiTask task) {
      return new Task(task.id, task.status, task.error);
    }
  }

  public record Ask(@NotBlank @Size(max = 2000) String question) {}

  public record Conversation(String id, String paperId, Instant createdAt) {}

  public record Message(String id, String role, String content, Instant createdAt) {
    public static Message from(AiMessage message) {
      return new Message(message.id, message.role, message.content, message.createdAt);
    }
  }
}
