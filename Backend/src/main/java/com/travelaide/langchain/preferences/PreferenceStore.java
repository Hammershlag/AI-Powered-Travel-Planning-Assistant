package com.travelaide.langchain.preferences;

import lombok.CustomLog;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@CustomLog
@Component
public class PreferenceStore {
  private final Map<String, UserPreferences> storage = new ConcurrentHashMap<>();

  public void savePreference(String key, String value, String conversationId) {
    log.info("[conv-id:{}] Adding temporary preference {}: {}", conversationId, key, value);
    String actualKey =
        storage
            .computeIfAbsent(conversationId, k -> new UserPreferences())
            .addPreference(key, value);
    if (!actualKey.equals(key)) {
      log.info(
          "[conv-id:{}] Key collision detected. Saved as {} instead of {}",
          conversationId,
          actualKey,
          key);
    }
    log.info(
        "Current preferences for conversation {}: {}",
        conversationId,
        storage.get(conversationId).getPreferences());
  }

  public void deletePreference(String key, String conversationId) {
    storage.computeIfAbsent(conversationId, k -> new UserPreferences()).removePreference(key);
    log.info("Removing preference \"{}\" from temporary storage", key);
  }

  public Map<String, String> getPreferences(String conversationId) {
    return storage.getOrDefault(conversationId, new UserPreferences()).getPreferences();
  }

  public void clearLocalPreferences(String conversationId) {
    storage.remove(conversationId);
  }

  @Data
  public static class UserPreferences {
    private Map<String, String> preferences = new ConcurrentHashMap<>();

    public String addPreference(String key, String value) {
      if (!preferences.containsKey(key)) {
        preferences.put(key, value);
        return key;
      }

      if (preferences.get(key).equals(value)) {
        return key;
      }

      // Key exists but value is different. Find next available suffix.
      int i = 1;
      while (true) {
        String candidateKey = key + "_" + i;

        // Check if this candidate key is free
        if (!preferences.containsKey(candidateKey)) {
          preferences.put(candidateKey, value);
          return candidateKey;
        }

        // Check if this candidate key already holds our value
        if (preferences.get(candidateKey).equals(value)) {
          return candidateKey;
        }

        i++;
      }
    }

    public void removePreference(String key) {
      preferences.remove(key);
    }
  }
}
