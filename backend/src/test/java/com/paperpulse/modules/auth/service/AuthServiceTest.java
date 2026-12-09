package com.paperpulse.modules.auth.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.auth.dto.AuthDtos;
import com.paperpulse.modules.user.model.User;
import com.paperpulse.modules.user.service.UserService;
import com.paperpulse.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class AuthServiceTest {
  @Test
  void rejectsIncorrectPasswordWithoutIssuingToken() {
    UserService users = mock(UserService.class);
    JwtService jwt = mock(JwtService.class);
    var encoder = new BCryptPasswordEncoder();
    User user = new User();
    user.id = "u1";
    user.email = "reader@example.com";
    user.passwordHash = encoder.encode("correct-password");
    when(users.findByEmail("reader@example.com")).thenReturn(Optional.of(user));
    StringRedisTemplate redis = mock(StringRedisTemplate.class);
    ValueOperations<String, String> ops = mock(ValueOperations.class);
    when(redis.opsForValue()).thenReturn(ops);
    when(ops.increment(anyString())).thenReturn(1L);
    var auth = new AuthService(users, encoder, jwt, redis);
    assertThrows(
        ApiException.class,
        () -> auth.login(new AuthDtos.Login("reader@example.com", "wrong-password"), "127.0.0.1"));
    verifyNoInteractions(jwt);
  }
}
