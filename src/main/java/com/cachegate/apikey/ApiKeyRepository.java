package com.cachegate.apikey;

import java.util.Optional;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {
  Optional<ApiKey> findByKeyHashAndRevokedAtIsNull(String keyHash);
  List<ApiKey> findByProjectIdAndRevokedAtIsNull(UUID projectId);
}
