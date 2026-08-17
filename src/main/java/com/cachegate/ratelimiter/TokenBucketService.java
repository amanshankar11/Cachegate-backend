package com.cachegate.ratelimiter;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class TokenBucketService {
  private static final Logger log = LoggerFactory.getLogger(TokenBucketService.class);
  @SuppressWarnings({"unchecked", "rawtypes"})
  private static final DefaultRedisScript<List<Long>> SCRIPT = new DefaultRedisScript<>(
      "local d=redis.call('HMGET',KEYS[1],'t','u'); local t=tonumber(d[1]) or tonumber(ARGV[1]); local u=tonumber(d[2]) or tonumber(ARGV[4]); local n=math.min(tonumber(ARGV[1]),t+(tonumber(ARGV[4])-u)*tonumber(ARGV[1])/tonumber(ARGV[2])); local ok=n>=1; if ok then n=n-1 end; redis.call('HMSET',KEYS[1],'t',n,'u',ARGV[4]); redis.call('PEXPIRE',KEYS[1],tonumber(ARGV[2])); return {ok and 1 or 0,math.floor(n),tonumber(ARGV[4])+tonumber(ARGV[2])}",
      (Class) List.class);
  private final StringRedisTemplate redis;

  public TokenBucketService(StringRedisTemplate redis) {
    this.redis = redis;
  }

  public Result check(String redisKey, long limit, long windowMillis) {
    try {
      List<Long> values = redis.execute(SCRIPT, List.of(redisKey), Long.toString(limit), Long.toString(windowMillis), "0",
          Long.toString(System.currentTimeMillis()));
      if (values == null || values.size() < 3) {
        throw new IllegalStateException("Redis rate-limit script returned an incomplete result");
      }
      return new Result(values.get(0) == 1, values.get(1), values.get(2), false);
    } catch (DataAccessException | IllegalStateException ex) {
      log.warn("Redis is unavailable; failing open for rate-limit key {}", redisKey, ex);
      long now = System.currentTimeMillis();
      return new Result(true, limit, now + windowMillis, true);
    }
  }

  public record Result(boolean allowed, long remaining, long resetAt, boolean degraded) {
  }
}
