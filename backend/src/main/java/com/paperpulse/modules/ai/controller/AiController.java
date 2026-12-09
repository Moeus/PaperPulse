package com.paperpulse.modules.ai.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.ai.dto.AiDtos;
import com.paperpulse.modules.ai.service.AiService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1")
public class AiController {
  private final AiService ai;

  public AiController(AiService ai) {
    this.ai = ai;
  }

  @GetMapping("/papers/{id}/ai/{type}")
  public ApiResponse<AiDtos.Result> result(
      @PathVariable String id,
      @PathVariable String type,
      @RequestParam(defaultValue = "zh") String language) {
    return ApiResponse.ok(ai.result(id, type, language));
  }

  @PostMapping("/papers/{id}/ai/{type}")
  public ApiResponse<AiDtos.Task> generate(
      Authentication auth,
      @PathVariable String id,
      @PathVariable String type,
      @RequestParam(defaultValue = "zh") String language) {
    return ApiResponse.ok(ai.generate(auth.getName(), id, type, language));
  }

  @GetMapping("/ai/tasks/{id}")
  public ApiResponse<AiDtos.Task> task(Authentication auth, @PathVariable String id) {
    return ApiResponse.ok(ai.task(auth.getName(), id));
  }

  @PostMapping("/papers/{id}/ai/conversations")
  public ApiResponse<AiDtos.Conversation> conversation(
      Authentication auth, @PathVariable String id) {
    var conversation = ai.conversation(auth.getName(), id);
    return ApiResponse.ok(
        new AiDtos.Conversation(conversation.id, conversation.paperId, conversation.createdAt));
  }

  @GetMapping("/ai/conversations/{id}")
  public ApiResponse<List<AiDtos.Message>> history(Authentication auth, @PathVariable String id) {
    return ApiResponse.ok(
        ai.history(auth.getName(), id).stream().map(AiDtos.Message::from).toList());
  }

  @PostMapping(
      value = "/ai/conversations/{id}/messages/stream",
      produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter ask(
      Authentication auth, @PathVariable String id, @Valid @RequestBody AiDtos.Ask input) {
    return ai.ask(auth.getName(), id, input.question());
  }
}
