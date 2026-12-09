package com.paperpulse.modules.auth.dto;

import com.paperpulse.modules.user.dto.UserDto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
  private AuthDtos() {}

  public record Register(
      @Email @NotBlank String email,
      @Size(min = 8, max = 100) String password,
      @NotBlank @Size(max = 60) String displayName) {}

  public record Login(@Email @NotBlank String email, @NotBlank String password) {}

  public record Session(String accessToken, UserDto user) {}
}
