package com.travelaide.langchain.agents.activities.storage;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.travelaide.langchain.agents.activities.ActivityAgentTemplate;
import java.util.Map;
import java.util.Set;
import lombok.NonNull;
import org.springframework.stereotype.Service;

@Service
public class ActivityAgentStore {

  private final Cache<@NonNull String, ActivityAgentTemplate> attractionAgentTemplates;

  public ActivityAgentStore(ActivityAgentStoreConfig config) {
    this.attractionAgentTemplates =
        Caffeine.newBuilder()
            .expireAfterAccess(config.getTtl())
            .maximumSize(config.getMaxValue())
            .build();
  }

  public void put(String key, ActivityAgentTemplate value) {
    attractionAgentTemplates.put(key, value);
  }

  public ActivityAgentTemplate get(String key) {
    return attractionAgentTemplates.getIfPresent(key);
  }

  public boolean containsKey(String key) {
    return attractionAgentTemplates.asMap().containsKey(key);
  }

  public void remove(String key) {
    attractionAgentTemplates.invalidate(key);
  }

  public Set<String> getCachedKeys() {
    return attractionAgentTemplates.asMap().keySet();
  }

  public Map<String, ActivityAgentTemplate> getAllCached() {
    return attractionAgentTemplates.asMap();
  }
}
