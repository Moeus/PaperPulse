package com.paperpulse.modules.user.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public class User {
  @Id public String id;

  @Indexed(unique = true)
  public String email;

  public String passwordHash;
  public String displayName;
  public String refreshTokenHash;
  public Instant refreshTokenExpiresAt;
  public Instant createdAt = Instant.now();
}
