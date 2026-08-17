package com.cachegate.apikey;

import com.cachegate.project.Project;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "api_keys")
public class ApiKey {
  @Id @GeneratedValue private UUID id;
  @ManyToOne(optional = false) private Project project;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private ServiceType service;
  @Column(nullable = false, unique = true) private String keyHash;
  @Column(nullable = false) private String prefix;
  private Instant revokedAt;
  protected ApiKey() {}
  public ApiKey(Project project, ServiceType service, String keyHash, String prefix) {
    this.project = project; this.service = service; this.keyHash = keyHash; this.prefix = prefix;
  }
  public UUID getId() { return id; }
  public Project getProject() { return project; }
  public ServiceType getService() { return service; }
  public String getPrefix() { return prefix; }
  public void revoke() { revokedAt = Instant.now(); }
}
