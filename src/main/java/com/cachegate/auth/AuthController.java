package com.cachegate.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
  private final UserRepository users;
  private final PasswordEncoder passwords;
  private final JwtService jwt;

  public AuthController(UserRepository users, PasswordEncoder passwords, JwtService jwt) {
    this.users = users;
    this.passwords = passwords;
    this.jwt = jwt;
  }

  record SignupRequest(@NotBlank @Size(max = 60) String firstName,
      @NotBlank @Size(max = 60) String lastName, @Email @NotBlank String email,
      @NotBlank @Size(min = 8) String password) {
  }

  record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
  }

  record AuthResponse(String accessToken, String email) {
  }

  @PostMapping("/signup")
  ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest body) {
    String email = body.email().trim().toLowerCase();
    if (users.findByEmailIgnoreCase(email).isPresent())
      throw new IllegalArgumentException("An account with this email already exists");
    users.save(new User(email, passwords.encode(body.password()), body.firstName().trim(), body.lastName().trim()));
    return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(jwt.create(email), email));
  }

  @PostMapping("/login")
  ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest body) {
    User user = users.findByEmailIgnoreCase(body.email().trim())
        .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
    if (!passwords.matches(body.password(), user.getPasswordHash()))
      throw new IllegalArgumentException("Invalid email or password");
    return ResponseEntity.ok(new AuthResponse(jwt.create(user.getEmail()), user.getEmail()));
  }
}
