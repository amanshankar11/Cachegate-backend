package com.cachegate.common;

import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class RedisKeyFactory {
  public String cache(UUID projectId, String key) {
    return "cache:" + projectId + ":" + key;
  }

  public String rateLimit(UUID projectId, String identifier) {
    return "rate:" + projectId + ":" + identifier;
  }
}
