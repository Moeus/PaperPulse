package com.paperpulse.modules.user.dto;

import com.paperpulse.modules.user.model.User;

public record UserDto(String id, String email, String displayName) {
  public static UserDto from(User user) {
    return new UserDto(user.id, user.email, user.displayName);
  }
}
