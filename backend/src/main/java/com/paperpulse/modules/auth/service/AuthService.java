package com.paperpulse.modules.auth.service;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.auth.dto.AuthDtos;
import com.paperpulse.modules.user.dto.UserDto;
import com.paperpulse.modules.user.model.User;
import com.paperpulse.modules.user.service.UserService;
import com.paperpulse.security.JwtService;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserService users;
  private final PasswordEncoder passwords;
  private final JwtService jwt;
  private final StringRedisTemplate redis;
  private final SecureRandom random = new SecureRandom();

  public record Issued(AuthDtos.Session session, String refreshToken) {}

  public AuthService(
      UserService users, PasswordEncoder passwords, JwtService jwt, StringRedisTemplate redis) {
    this.users = users;
    this.passwords = passwords;
    this.jwt = jwt;
    this.redis = redis;
  }

  public Issued register(AuthDtos.Register input) {
    User user = users.create(input.email(), input.displayName(), input.password(), passwords);
    return issue(user);
  }

  public Issued login(AuthDtos.Login input, String clientIp) {
    String key =
        "auth:login:"
            + hash(input.email().trim().toLowerCase())
            + ":"
            + clientIp
            + ":"
            + (System.currentTimeMillis() / 60000);
    Long attempts = redis.opsForValue().increment(key);
    if (attempts != null && attempts == 1) redis.expire(key, Duration.ofMinutes(2));
    if (attempts != null && attempts > 10)
      throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many login attempts");
    User user =
        users
            .findByEmail(input.email().trim().toLowerCase())
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    if (!passwords.matches(input.password(), user.passwordHash))
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    return issue(user);
  }

  public Issued refresh(String token) {
    User user = fromRefresh(token);
    return issue(user);
  }

  public void logout(String token) {
    try {
      users.clearRefresh(fromRefresh(token).id);
    } catch (RuntimeException ignored) {
    }
  }

  private User fromRefresh(String token) {
    if (token == null || !token.contains("."))
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    String id = token.substring(0, token.indexOf('.'));
    User user;
    try {
      user = users.find(id);
    } catch (RuntimeException ex) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    }
    if (user.refreshTokenHash == null
        || user.refreshTokenExpiresAt == null
        || user.refreshTokenExpiresAt.isBefore(Instant.now())
        || !MessageDigest.isEqual(user.refreshTokenHash.getBytes(), hash(token).getBytes()))
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    return user;
  }

  private Issued issue(User user) {
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    String refresh = user.id + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    users.setRefresh(user.id, hash(refresh), Instant.now().plus(Duration.ofDays(30)));
    return new Issued(new AuthDtos.Session(jwt.issue(user.id), UserDto.from(user)), refresh);
  }

  private String hash(String value) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256")
                  .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    } catch (Exception ex) {
      throw new IllegalStateException(ex);
    }
  }
}
