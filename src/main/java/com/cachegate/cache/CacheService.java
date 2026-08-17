package com.cachegate.cache;

import com.cachegate.apikey.*;
import com.cachegate.common.RedisKeyFactory;
import com.cachegate.project.Project;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class CacheService {
  private static final Logger log = LoggerFactory.getLogger(CacheService.class);
  private final ApiKeyService keys; private final StringRedisTemplate redis; private final RedisKeyFactory names; private final CacheMissResolver resolver; private final ObjectMapper json;
  public CacheService(ApiKeyService keys, StringRedisTemplate redis, RedisKeyFactory names, CacheMissResolver resolver, ObjectMapper json) { this.keys=keys; this.redis=redis; this.names=names; this.resolver=resolver; this.json=json; }
  public Map<String,Object> get(String apiKey,String key) throws Exception { Project p=keys.authenticate(apiKey,ServiceType.CACHE); String name=names.cache(p.getId(),key); try { String value=redis.opsForValue().get(name); if(value!=null)return Map.of("hit",true,"value",json.readTree(value)); String resolved=resolver.resolve(p,key); if(resolved==null)return Map.of("hit",false,"message","Cache miss; configure requestUrl"); redis.opsForValue().set(name,resolved,Duration.ofMinutes(5));return Map.of("hit",false,"value",json.readTree(resolved)); } catch(DataAccessException ex) { log.warn("Redis is unavailable; bypassing cache for project {}",p.getId(),ex); String resolved=resolver.resolve(p,key); if(resolved==null)return Map.of("hit",false,"degraded",true,"message","Cache storage is unavailable and no callback is configured"); return Map.of("hit",false,"degraded",true,"value",json.readTree(resolved)); } }
  public Map<String,Object> put(String apiKey,String key,JsonNode value,long ttl) throws Exception { Project p=keys.authenticate(apiKey,ServiceType.CACHE);try {redis.opsForValue().set(names.cache(p.getId(),key),json.writeValueAsString(value),Duration.ofSeconds(ttl));return Map.of("stored",true,"ttl",ttl);}catch(DataAccessException ex){log.warn("Redis is unavailable; cache write rejected for project {}",p.getId(),ex);throw new CacheStorageUnavailableException(ex);} }
  public void delete(String apiKey,String key){Project p=keys.authenticate(apiKey,ServiceType.CACHE);try{redis.delete(names.cache(p.getId(),key));}catch(DataAccessException ex){log.warn("Redis is unavailable; cache delete rejected for project {}",p.getId(),ex);throw new CacheStorageUnavailableException(ex);}}
}
