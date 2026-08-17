package com.cachegate.cache;

import com.cachegate.project.Project;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class CacheMissResolver {
  private static final Duration CALLBACK_TIMEOUT = Duration.ofSeconds(3);
  private final RestClient callbackClient;
  private final CallbackUrlValidator callbackUrls;

  public CacheMissResolver(CallbackUrlValidator callbackUrls) {
    this.callbackUrls = callbackUrls;
    SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(CALLBACK_TIMEOUT);
    requestFactory.setReadTimeout(CALLBACK_TIMEOUT);
    callbackClient = RestClient.builder().requestFactory(requestFactory).build();
  }

  public String resolve(Project project, String key) {
    String url = callbackUrls.validateOrNull(project.getRequestUrl());
    if (url == null) return null;
    try {
      return callbackClient.get().uri(url + (url.contains("?") ? "&" : "?") + "key=" + key).retrieve().body(String.class);
    } catch (Exception exception) {
      throw new CacheCallbackException("The project's cache callback is unavailable", exception);
    }
  }
}
