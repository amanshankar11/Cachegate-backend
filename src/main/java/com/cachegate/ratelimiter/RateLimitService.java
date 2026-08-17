package com.cachegate.ratelimiter;

import com.cachegate.apikey.*;
import com.cachegate.common.RedisKeyFactory;
import com.cachegate.project.Project;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {
  private final ApiKeyService keys;
  private final RedisKeyFactory names;
  private final TokenBucketService bucket;

  public RateLimitService(ApiKeyService keys, RedisKeyFactory names, TokenBucketService bucket) {
    this.keys = keys;
    this.names = names;
    this.bucket = bucket;
  }

  public TokenBucketService.Result check(String apiKey, String identifier, long limit, String window) {
    Project project = keys.authenticate(apiKey, ServiceType.RATE_LIMITER);
    return bucket.check(names.rateLimit(project.getId(), identifier), limit, parseWindow(window));
  }

  private long parseWindow(String window) {
    try {
      long count = Long.parseLong(window.substring(0, window.length() - 1));
      return switch (window.charAt(window.length() - 1)) {
        case 's' -> count * 1000;
        case 'm' -> count * 60000;
        case 'h' -> count * 3600000;
        default -> throw new IllegalArgumentException();
      };
    } catch (Exception e) {
      throw new IllegalArgumentException("window must look like 30s, 1m, or 1h");
    }
  }
}
