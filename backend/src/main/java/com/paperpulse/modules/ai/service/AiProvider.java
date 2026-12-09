package com.paperpulse.modules.ai.service;

import java.util.List;
import java.util.function.Consumer;

public interface AiProvider {
  record Message(String role, String content) {}

  boolean available();

  String complete(List<Message> messages) throws Exception;

  String stream(List<Message> messages, Consumer<String> onDelta) throws Exception;
}
