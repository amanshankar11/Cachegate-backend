package com.cachegate.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cachegate_users")
public class User {
  @Id
  @GeneratedValue
  private UUID id;
  @Column(nullable = false, unique = true)
  private String email;
  @Column(nullable = false)
  private String passwordHash;
  @Column
  private String firstName;
  @Column
  private String lastName;
  @Column(nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected User() {
  }

  public User(String email, String passwordHash, String firstName, String lastName) {
    this.email = email;
    this.passwordHash = passwordHash;
    this.firstName = firstName;
    this.lastName = lastName;
  }

  public UUID getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public String getFirstName() { return firstName; }
  public String getLastName() { return lastName; }
}
