package com.cachegate.project;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByOwnerEmailIgnoreCase(String email);

    Optional<Project> findByIdAndOwnerEmailIgnoreCase(UUID id, String email);
}
