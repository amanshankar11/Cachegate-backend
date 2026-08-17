package com.cachegate.apikey;

import com.cachegate.project.Project;
import com.cachegate.project.ProjectService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ApiKeyService {
  private final ApiKeyRepository keys;
  private final ProjectService projects;
  public ApiKeyService(ApiKeyRepository keys, ProjectService projects) { this.keys = keys; this.projects = projects; }
  public CreatedKey create(UUID projectId, String ownerEmail, ServiceType service) {
    Project project = projects.owned(projectId, ownerEmail);
    byte[] bytes = new byte[24]; new SecureRandom().nextBytes(bytes);
    String raw = "cg_" + service.name().toLowerCase() + "_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    ApiKey saved = keys.save(new ApiKey(project, service, hash(raw), raw.substring(0, 14)));
    return new CreatedKey(saved.getId(), service, saved.getPrefix(), raw);
  }
  public Project authenticate(String raw, ServiceType expected) {
    if (raw == null || raw.isBlank()) throw new IllegalArgumentException("X-API-Key is required");
    ApiKey key = keys.findByKeyHashAndRevokedAtIsNull(hash(raw)).orElseThrow(() -> new IllegalArgumentException("Invalid API key"));
    if (key.getService() != expected) throw new IllegalArgumentException("API key is for a different service");
    return key.getProject();
  }
  public void revoke(UUID projectId, UUID keyId, String ownerEmail) {
    Project project = projects.owned(projectId, ownerEmail);
    ApiKey key = keys.findById(keyId).orElseThrow(() -> new IllegalArgumentException("Key not found"));
    if (!key.getProject().getId().equals(project.getId())) throw new IllegalArgumentException("Key not found");
    key.revoke(); keys.save(key);
  }
  public List<KeySummary> list(UUID projectId, String ownerEmail) {
    projects.owned(projectId, ownerEmail);
    return keys.findByProjectIdAndRevokedAtIsNull(projectId).stream()
        .map(key -> new KeySummary(key.getId(), key.getService(), key.getPrefix())).toList();
  }
  private static String hash(String value) {
    try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
    catch (Exception error) { throw new IllegalStateException(error); }
  }
  public record CreatedKey(UUID id, ServiceType service, String prefix, String key) {}
  public record KeySummary(UUID id, ServiceType service, String prefix) {}
}
