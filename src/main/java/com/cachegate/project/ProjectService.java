package com.cachegate.project;

import com.cachegate.auth.*;
import com.cachegate.cache.CallbackUrlValidator;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class ProjectService {
    private final ProjectRepository projects;
    private final UserRepository users;
    private final CallbackUrlValidator callbackUrls;

    public ProjectService(ProjectRepository p, UserRepository u, CallbackUrlValidator callbackUrls) {
        projects = p;
        users = u;
        this.callbackUrls = callbackUrls;
    }

    public Project create(String email, String name, String url) {
        User user = users.findByEmailIgnoreCase(email).orElseThrow();
        return projects.save(new Project(user, name.trim(), callbackUrls.validateOrNull(url)));
    }

    public List<Project> list(String email) {
        return projects.findByOwnerEmailIgnoreCase(email);
    }

    public Project owned(UUID id, String email) {
        return projects.findByIdAndOwnerEmailIgnoreCase(id, email)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));
    }

    public Project updateRequestUrl(UUID id, String email, String requestUrl) {
        Project project = owned(id, email);
        project.setRequestUrl(callbackUrls.validateOrNull(requestUrl));
        return projects.save(project);
    }
}
