package com.cachegate.apikey;

import java.security.Principal;
import java.util.UUID;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects/{projectId}/keys")
public class ApiKeyController {
  private final ApiKeyService service;
  public ApiKeyController(ApiKeyService service) { this.service = service; }
  public record ApiKeyResponse(UUID id, String service, String prefix, String key) {}
  public record ApiKeySummary(UUID id, String service, String prefix) {}
  @GetMapping
  ResponseEntity<List<ApiKeySummary>> list(@PathVariable UUID projectId, Principal principal) {
    List<ApiKeySummary> result = service.list(projectId, principal.getName()).stream()
        .map(key -> new ApiKeySummary(key.id(), key.service().name().toLowerCase(), key.prefix())).toList();
    return ResponseEntity.ok(result);
  }
  @PostMapping
  ResponseEntity<ApiKeyResponse> create(@PathVariable UUID projectId, @RequestParam("service") ServiceType serviceType, Principal principal) {
    ApiKeyService.CreatedKey key = service.create(projectId, principal.getName(), serviceType);
    return ResponseEntity.status(HttpStatus.CREATED).body(new ApiKeyResponse(key.id(), key.service().name().toLowerCase(), key.prefix(), key.key()));
  }
  @DeleteMapping("/{keyId}")
  ResponseEntity<Void> revoke(@PathVariable UUID projectId, @PathVariable UUID keyId, Principal principal) {
    service.revoke(projectId, keyId, principal.getName()); return ResponseEntity.noContent().build();
  }
}
