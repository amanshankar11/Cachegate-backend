package com.cachegate.common;

import com.cachegate.cache.CacheCallbackException;
import com.cachegate.cache.CacheStorageUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
  public record ApiError(Instant timestamp, int status, String error, String message, String path,
      Map<String, String> fields) {
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> fields = ex.getBindingResult().getFieldErrors().stream()
        .collect(java.util.stream.Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (a, b) -> a));
    return response(HttpStatus.BAD_REQUEST, "Validation failed", request, fields);
  }

  @ExceptionHandler({ IllegalArgumentException.class, ConstraintViolationException.class,
      HttpMessageNotReadableException.class })
  ResponseEntity<ApiError> badRequest(Exception ex, HttpServletRequest request) {
    return response(HttpStatus.BAD_REQUEST, ex.getMessage() == null ? "Malformed request" : ex.getMessage(), request,
        Map.of());
  }

  @ExceptionHandler(CacheCallbackException.class)
  ResponseEntity<ApiError> callbackUnavailable(CacheCallbackException ex, HttpServletRequest request) {
    return response(HttpStatus.GATEWAY_TIMEOUT, "The project's cache callback did not respond in time", request, Map.of());
  }

  @ExceptionHandler(CacheStorageUnavailableException.class)
  ResponseEntity<ApiError> cacheStorageUnavailable(CacheStorageUnavailableException ex, HttpServletRequest request) {
    return response(HttpStatus.SERVICE_UNAVAILABLE, "Cache storage is temporarily unavailable", request, Map.of());
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ApiError> fallback(Exception ex, HttpServletRequest request) {
    return response(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred", request, Map.of());
  }

  private ResponseEntity<ApiError> response(HttpStatus status, String message, HttpServletRequest request,
      Map<String, String> fields) {
    return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(), status.getReasonPhrase(),
        message, request.getRequestURI(), fields));
  }
}
