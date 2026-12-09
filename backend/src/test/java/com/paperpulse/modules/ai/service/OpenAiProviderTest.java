package com.paperpulse.modules.ai.service;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;

class OpenAiProviderTest {
  @Test
  void missingKeyNeverCallsProvider() {
    OpenAiProvider provider =
        new OpenAiProvider(new ObjectMapper(), "https://api.example.com/v1", "", "model");
    assertFalse(provider.available());
    assertThrows(
        IllegalStateException.class,
        () -> provider.complete(List.of(new AiProvider.Message("user", "question"))));
  }
}
