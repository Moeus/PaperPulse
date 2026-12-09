package com.paperpulse.modules.auth.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.auth.dto.AuthDtos;
import com.paperpulse.modules.auth.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private final AuthService auth;

  public AuthController(AuthService auth) {
    this.auth = auth;
  }

  @PostMapping("/register")
  public ApiResponse<AuthDtos.Session> register(
      @Valid @RequestBody AuthDtos.Register input,
      HttpServletResponse response,
      HttpServletRequest request) {
    var issued = auth.register(input);
    cookie(response, issued.refreshToken(), request, false);
    return ApiResponse.ok(issued.session());
  }

  @PostMapping("/login")
  public ApiResponse<AuthDtos.Session> login(
      @Valid @RequestBody AuthDtos.Login input,
      HttpServletResponse response,
      HttpServletRequest request) {
    var issued = auth.login(input, request.getRemoteAddr());
    cookie(response, issued.refreshToken(), request, false);
    return ApiResponse.ok(issued.session());
  }

  @PostMapping("/refresh")
  public ApiResponse<AuthDtos.Session> refresh(
      HttpServletRequest request, HttpServletResponse response) {
    var issued = auth.refresh(refreshCookie(request));
    cookie(response, issued.refreshToken(), request, false);
    return ApiResponse.ok(issued.session());
  }

  @PostMapping("/logout")
  public ApiResponse<Boolean> logout(HttpServletRequest request, HttpServletResponse response) {
    auth.logout(refreshCookie(request));
    cookie(response, "", request, true);
    return ApiResponse.ok(true);
  }

  private String refreshCookie(HttpServletRequest request) {
    if (request.getCookies() == null) return null;
    for (Cookie c : request.getCookies())
      if ("paperpulse_refresh".equals(c.getName())) return c.getValue();
    return null;
  }

  private void cookie(
      HttpServletResponse response, String token, HttpServletRequest request, boolean clear) {
    boolean secure =
        request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
    ResponseCookie cookie =
        ResponseCookie.from("paperpulse_refresh", token)
            .httpOnly(true)
            .secure(secure)
            .sameSite("Strict")
            .path("/api/v1/auth")
            .maxAge(clear ? Duration.ZERO : Duration.ofDays(30))
            .build();
    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
  }
}
