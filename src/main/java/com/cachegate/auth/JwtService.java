package com.cachegate.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final Key key;
  private final Duration lifetime;

  public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-hours}") long hours) {
    if (secret.length() < 32)
      throw new IllegalArgumentException("JWT_SECRET must contain at least 32 characters");
    key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    lifetime = Duration.ofHours(hours);
  }

  public String create(String email) {
    Instant now = Instant.now();
    return Jwts.builder().subject(email).issuedAt(Date.from(now)).expiration(Date.from(now.plus(lifetime)))
        .signWith(key).compact();
  }

  public String subject(String token) {
    return Jwts.parser().verifyWith((javax.crypto.SecretKey) key).build().parseSignedClaims(token).getPayload()
        .getSubject();
  }
}
