package com.cachegate.ratelimiter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ratelimit")
public class RateLimitController {
  private final RateLimitService service;

  public RateLimitController(RateLimitService service) {
    this.service = service;
  }

  public record RateLimitCheck(@NotBlank String identifier, @Min(1) @Max(100000) long limit, @NotBlank String window) {
  }

  @PostMapping("/check")
  ResponseEntity<Map<String, Object>> check(@RequestHeader("X-API-Key") String apiKey, @RequestBody @Valid RateLimitCheck body) {
    TokenBucketService.Result r = service.check(apiKey, body.identifier(), body.limit(), body.window());
    return ResponseEntity.ok(Map.of("allowed", r.allowed(), "remaining", r.remaining(), "resetAt", r.resetAt(),
        "degraded", r.degraded()));
  }
}
