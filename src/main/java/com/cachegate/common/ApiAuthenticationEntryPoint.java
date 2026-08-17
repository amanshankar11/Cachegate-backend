package com.cachegate.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {
  private final ObjectMapper json;
  public ApiAuthenticationEntryPoint(ObjectMapper json) { this.json = json; }
  @Override public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
    response.setStatus(HttpStatus.UNAUTHORIZED.value()); response.setContentType("application/json");
    json.writeValue(response.getOutputStream(), Map.of("timestamp", Instant.now().toString(), "status", 401, "error", "Unauthorized", "message", "Valid authentication is required", "path", request.getRequestURI()));
  }
}
