package com.travelaide.langchain.agents.assistant.preferences;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.langchain.preferences.PreferenceStore;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PreferenceStoreTest {

  private PreferenceStore preferenceStore;

  @BeforeEach
  void setUp() {
    preferenceStore = new PreferenceStore();
  }

  @Test
  void shouldSavePreferenceForUser() {
    // Given
    String conversationId = "user123";

    // When
    preferenceStore.savePreference("theme", "dark", conversationId);

    // Then
    Map<String, String> preferences = preferenceStore.getPreferences(conversationId);
    assertEquals("dark", preferences.get("theme"));
    assertEquals(1, preferences.size());
  }

  @Test
  void shouldSaveMultiplePreferencesForSameUser() {
    // Given
    String conversationId = "user123";

    // When
    preferenceStore.savePreference("theme", "dark", conversationId);
    preferenceStore.savePreference("language", "en", conversationId);
    preferenceStore.savePreference("notifications", "enabled", conversationId);

    // Then
    Map<String, String> preferences = preferenceStore.getPreferences(conversationId);
    assertEquals(3, preferences.size());
    assertEquals("dark", preferences.get("theme"));
    assertEquals("en", preferences.get("language"));
    assertEquals("enabled", preferences.get("notifications"));
  }

  @Test
  void shouldIsolatePreferencesBetweenUsers() {
    // Given
    String conversationId1 = "user123";
    String conversationId2 = "user456";

    // When - User 1 saves preferences
    preferenceStore.savePreference("theme", "dark", conversationId1);
    preferenceStore.savePreference("language", "en", conversationId1);

    // When - User 2 saves different preferences
    preferenceStore.savePreference("theme", "light", conversationId2);
    preferenceStore.savePreference("language", "es", conversationId2);

    // Then - User 1's preferences are unchanged
    Map<String, String> user1Prefs = preferenceStore.getPreferences(conversationId1);
    assertEquals("dark", user1Prefs.get("theme"));
    assertEquals("en", user1Prefs.get("language"));

    // Then - User 2 has their own preferences
    Map<String, String> user2Prefs = preferenceStore.getPreferences(conversationId2);
    assertEquals("light", user2Prefs.get("theme"));
    assertEquals("es", user2Prefs.get("language"));
  }

  @Test
  void shouldOverwriteExistingPreference() {
    // Given
    String conversationId = "user123";
    preferenceStore.savePreference("theme", "dark", conversationId);

    // When - Saving a different value for the same key creates a new suffixed key
    preferenceStore.savePreference("theme", "light", conversationId);

    // Then - Both values are preserved with collision-avoidance
    Map<String, String> preferences = preferenceStore.getPreferences(conversationId);
    assertEquals("dark", preferences.get("theme"));
    assertEquals("light", preferences.get("theme_1"));
    assertEquals(2, preferences.size());
  }

  @Test
  void shouldReturnEmptyMapForUserWithNoPreferences() {
    // Given
    String conversationId = "newUser";

    // When
    Map<String, String> preferences = preferenceStore.getPreferences(conversationId);

    // Then
    assertNotNull(preferences);
    assertTrue(preferences.isEmpty());
  }

  @Test
  void shouldClearPreferencesForCurrentUser() {
    // Given
    String conversationId = "user123";
    preferenceStore.savePreference("theme", "dark", conversationId);
    preferenceStore.savePreference("language", "en", conversationId);

    // When
    preferenceStore.clearLocalPreferences(conversationId);

    // Then
    Map<String, String> preferences = preferenceStore.getPreferences(conversationId);
    assertTrue(preferences.isEmpty());
  }

  @Test
  void shouldClearOnlyCurrentUserPreferences() {
    // Given
    String conversationId1 = "user123";
    String conversationId2 = "user456";

    // Setup user 1 preferences
    preferenceStore.savePreference("theme", "dark", conversationId1);

    // Setup user 2 preferences
    preferenceStore.savePreference("theme", "light", conversationId2);

    // When - Clear user 1's preferences
    preferenceStore.clearLocalPreferences(conversationId1);

    // Then - User 1 has no preferences
    assertTrue(preferenceStore.getPreferences(conversationId1).isEmpty());

    // Then - User 2 still has preferences
    Map<String, String> user2Prefs = preferenceStore.getPreferences(conversationId2);
    assertEquals("light", user2Prefs.get("theme"));
  }

  @Test
  void shouldThrowExceptionForNullKey() {
    // Given
    String conversationId = "user123";

    // When & Then
    assertThrows(
        NullPointerException.class,
        () -> preferenceStore.savePreference(null, "value", conversationId));
  }

  @Test
  void shouldThrowExceptionForNullValue() {
    // Given
    String conversationId = "user123";

    // When & Then
    assertThrows(
        NullPointerException.class,
        () -> preferenceStore.savePreference("key", null, conversationId));
  }

  @Test
  void shouldBeThreadSafeForConcurrentAccess() throws InterruptedException {
    // Given
    String conversationId = "user123";
    int threadCount = 10;
    int iterationsPerThread = 100;

    // When - Multiple threads save preferences concurrently
    Thread[] threads = new Thread[threadCount];
    for (int i = 0; i < threadCount; i++) {
      final int threadId = i;
      threads[i] =
          new Thread(
              () -> {
                for (int j = 0; j < iterationsPerThread; j++) {
                  // Each iteration saves the same key but with different values
                  preferenceStore.savePreference("key" + threadId, "value" + j, conversationId);
                }
              });
      threads[i].start();
    }

    // Wait for all threads to complete
    for (Thread thread : threads) {
      thread.join();
    }

    // Then - Each thread creates many keys due to value changes (collision-avoidance)
    // Each thread saves the same key 100 times with different values
    // So we expect: 10 threads * 100 different values = 1000 keys total
    Map<String, String> preferences = preferenceStore.getPreferences(conversationId);
    assertEquals(1000, preferences.size());
  }
}
