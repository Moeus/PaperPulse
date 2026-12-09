package com.paperpulse.modules.user.service;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.user.dto.UserDto;
import com.paperpulse.modules.user.model.User;
import com.paperpulse.modules.user.repository.UserRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserRepository users;

  public UserService(UserRepository users) {
    this.users = users;
  }

  public User find(String id) {
    return users
        .findById(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
  }

  public UserDto profile(String id) {
    return UserDto.from(find(id));
  }

  public UserDto rename(String id, String displayName) {
    User user = find(id);
    user.displayName = displayName.trim();
    return UserDto.from(users.save(user));
  }

  public User create(String email, String displayName, String password, PasswordEncoder encoder) {
    User user = new User();
    user.email = email.trim().toLowerCase();
    user.displayName = displayName.trim();
    user.passwordHash = encoder.encode(password);
    try {
      return users.save(user);
    } catch (DuplicateKeyException ex) {
      throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
    }
  }

  public Optional<User> findByEmail(String email) {
    return users.findByEmail(email.trim().toLowerCase());
  }

  public void setRefresh(String id, String hash, Instant expiresAt) {
    User user = find(id);
    user.refreshTokenHash = hash;
    user.refreshTokenExpiresAt = expiresAt;
    users.save(user);
  }

  public void clearRefresh(String id) {
    User user = find(id);
    user.refreshTokenHash = null;
    user.refreshTokenExpiresAt = null;
    users.save(user);
  }

  public void changePassword(
      String id, String current, String replacement, PasswordEncoder encoder) {
    User user = find(id);
    if (!encoder.matches(current, user.passwordHash))
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Current password is incorrect");
    user.passwordHash = encoder.encode(replacement);
    user.refreshTokenHash = null;
    user.refreshTokenExpiresAt = null;
    users.save(user);
  }
}
