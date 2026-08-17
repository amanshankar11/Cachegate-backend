package com.cachegate.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
public class ProjectController {
  private final ProjectService service;

  public ProjectController(ProjectService service) {
    this.service = service;
  }

  public record CreateProjectRequest(@NotBlank @Size(max = 80) String name, String requestUrl) {
  }

  public record ProjectResponse(UUID id, String name, String requestUrl) {
  }

  public record UpdateCacheSourceRequest(String requestUrl) {
  }

  @PostMapping
  ResponseEntity<ProjectResponse> create(@RequestBody @Valid CreateProjectRequest body, Principal principal) {
    return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(service.create(principal.getName(), body.name(), body.requestUrl())));
  }

  @GetMapping
  ResponseEntity<List<ProjectResponse>> list(Principal principal) {
    return ResponseEntity.ok(service.list(principal.getName()).stream().map(ProjectController::toResponse).toList());
  }

  @PatchMapping("/{id}/cache-source")
  ResponseEntity<ProjectResponse> updateCacheSource(@PathVariable UUID id,
      @RequestBody @Valid UpdateCacheSourceRequest body, Principal principal) {
    return ResponseEntity.ok(toResponse(service.updateRequestUrl(id, principal.getName(), body.requestUrl())));
  }

  static ProjectResponse toResponse(Project project) {
    return new ProjectResponse(project.getId(), project.getName(), project.getRequestUrl());
  }
}
