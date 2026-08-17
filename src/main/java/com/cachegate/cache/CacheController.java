package com.cachegate.cache;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cache")
public class CacheController {
  private final CacheService service;

  public CacheController(CacheService service) {
    this.service = service;
  }

  public record CacheWrite(JsonNode value, @Min(1) @Max(86400) long ttl) {
  }

  @GetMapping("/{cacheKey}")
  ResponseEntity<Map<String, Object>> get(@RequestHeader("X-API-Key") String apiKey,
      @PathVariable("cacheKey") String cacheKey) throws Exception {
    return ResponseEntity.ok(service.get(apiKey, cacheKey));
  }

  @PutMapping("/{cacheKey}")
  ResponseEntity<Map<String, Object>> put(@RequestHeader("X-API-Key") String apiKey,
      @PathVariable("cacheKey") String cacheKey,
      @RequestBody @Valid CacheWrite body) throws Exception {
    return ResponseEntity.ok(service.put(apiKey, cacheKey, body.value(), body.ttl()));
  }

  @DeleteMapping("/{cacheKey}")
  ResponseEntity<Void> delete(@RequestHeader("X-API-Key") String apiKey,
      @PathVariable("cacheKey") String cacheKey) {
    service.delete(apiKey, cacheKey); return ResponseEntity.noContent().build();
  }
}
