package com.paperpulse.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class JwtServiceTest {
  @Test
  void rejectsTamperedToken() {
    JwtService jwt = new JwtService("test-secret-with-more-than-thirty-two-bytes");
    String token = jwt.issue("reader-1");
    assertEquals("reader-1", jwt.subject(token));
    int signature = token.lastIndexOf('.') + 1;
    String replacement = token.charAt(signature) == 'A' ? "B" : "A";
    String tampered = token.substring(0, signature) + replacement + token.substring(signature + 1);
    assertThrows(RuntimeException.class, () -> jwt.subject(tampered));
  }
}
