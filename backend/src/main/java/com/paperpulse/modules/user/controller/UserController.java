package com.paperpulse.modules.user.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.user.dto.UserDto;
import com.paperpulse.modules.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {
  private final UserService users;
  private final PasswordEncoder passwords;

  public UserController(UserService users, PasswordEncoder passwords) {
    this.users = users;
    this.passwords = passwords;
  }

  public record Update(@NotBlank @Size(max = 60) String displayName) {}

  public record PasswordUpdate(
      @NotBlank String currentPassword, @Size(min = 8, max = 100) String newPassword) {}

  @GetMapping
  public ApiResponse<UserDto> me(Authentication auth) {
    return ApiResponse.ok(users.profile(auth.getName()));
  }

  @PatchMapping
  public ApiResponse<UserDto> update(Authentication auth, @Valid @RequestBody Update input) {
    return ApiResponse.ok(users.rename(auth.getName(), input.displayName()));
  }

  @PutMapping("/password")
  public ApiResponse<Boolean> password(
      Authentication auth, @Valid @RequestBody PasswordUpdate input) {
    users.changePassword(auth.getName(), input.currentPassword(), input.newPassword(), passwords);
    return ApiResponse.ok(true);
  }
}
