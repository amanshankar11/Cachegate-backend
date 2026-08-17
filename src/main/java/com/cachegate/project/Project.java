package com.cachegate.project;

import com.cachegate.auth.User;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "projects")
public class Project {
  @Id
  @GeneratedValue
  private UUID id;
  @ManyToOne(optional = false)
  private User owner;
  @Column(nullable = false)
  private String name;
  private String requestUrl;

  protected Project() {
  }

  public Project(User owner, String name, String requestUrl) {
    this.owner = owner;
    this.name = name;
    this.requestUrl = requestUrl;
  }

  public UUID getId() {
    return id;
  }

  public User getOwner() {
    return owner;
  }

  public String getName() {
    return name;
  }

  public String getRequestUrl() {
    return requestUrl;
  }

  public void setRequestUrl(String requestUrl) {
    this.requestUrl = requestUrl;
  }
}
