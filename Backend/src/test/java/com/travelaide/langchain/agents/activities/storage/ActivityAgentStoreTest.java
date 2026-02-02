package com.travelaide.langchain.agents.activities.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.travelaide.langchain.agents.activities.ActivityAgentTemplate;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActivityAgentStoreTest {

  @Mock private ActivityAgentStoreConfig config;

  @Mock private ActivityAgentTemplate mockTemplate1;

  @Mock private ActivityAgentTemplate mockTemplate2;

  private ActivityAgentStore store;

  @BeforeEach
  void setUp() {
    when(config.getTtl()).thenReturn(Duration.ofMinutes(10));
    when(config.getMaxValue()).thenReturn(100);
    store = new ActivityAgentStore(config);
  }

  @Test
  void shouldPutAndGetAgentTemplate() {
    // Given
    String key = "test-key";

    // When
    store.put(key, mockTemplate1);
    ActivityAgentTemplate result = store.get(key);

    // Then
    assertThat(result).isEqualTo(mockTemplate1);
  }

  @Test
  void shouldReturnNullForNonExistentKey() {
    // Given
    String nonExistentKey = "non-existent";

    // When
    ActivityAgentTemplate result = store.get(nonExistentKey);

    // Then
    assertThat(result).isNull();
  }

  @Test
  void shouldReturnTrueWhenKeyExists() {
    // Given
    String key = "existing-key";
    store.put(key, mockTemplate1);

    // When
    boolean exists = store.containsKey(key);

    // Then
    assertThat(exists).isTrue();
  }

  @Test
  void shouldReturnFalseWhenKeyDoesNotExist() {
    // Given
    String key = "non-existent-key";

    // When
    boolean exists = store.containsKey(key);

    // Then
    assertThat(exists).isFalse();
  }

  @Test
  void shouldRemoveKey() {
    // Given
    String key = "key-to-remove";
    store.put(key, mockTemplate1);
    assertThat(store.containsKey(key)).isTrue();

    // When
    store.remove(key);

    // Then
    assertThat(store.containsKey(key)).isFalse();
    assertThat(store.get(key)).isNull();
  }

  @Test
  void shouldReturnAllCachedKeys() {
    // Given
    store.put("key1", mockTemplate1);
    store.put("key2", mockTemplate2);

    // When
    Set<String> keys = store.getCachedKeys();

    // Then
    assertThat(keys).containsExactlyInAnyOrder("key1", "key2");
  }

  @Test
  void shouldReturnEmptySetWhenNoKeysCached() {
    // When
    Set<String> keys = store.getCachedKeys();

    // Then
    assertThat(keys).isEmpty();
  }

  @Test
  void shouldReturnAllCachedEntries() {
    // Given
    store.put("key1", mockTemplate1);
    store.put("key2", mockTemplate2);

    // When
    Map<String, ActivityAgentTemplate> allCached = store.getAllCached();

    // Then
    assertThat(allCached)
        .hasSize(2)
        .containsEntry("key1", mockTemplate1)
        .containsEntry("key2", mockTemplate2);
  }

  @Test
  void shouldReturnEmptyMapWhenNothingCached() {
    // When
    Map<String, ActivityAgentTemplate> allCached = store.getAllCached();

    // Then
    assertThat(allCached).isEmpty();
  }

  @Test
  void shouldOverwriteExistingKey() {
    // Given
    String key = "duplicate-key";
    store.put(key, mockTemplate1);

    // When
    store.put(key, mockTemplate2);
    ActivityAgentTemplate result = store.get(key);

    // Then
    assertThat(result).isEqualTo(mockTemplate2);
    assertThat(store.getCachedKeys()).hasSize(1);
  }

  @Test
  void shouldHandleMultiplePutAndGetOperations() {
    // Given
    String key1 = "key1";
    String key2 = "key2";
    String key3 = "key3";

    // When
    store.put(key1, mockTemplate1);
    store.put(key2, mockTemplate2);
    store.put(key3, mockTemplate1);

    // Then
    assertThat(store.get(key1)).isEqualTo(mockTemplate1);
    assertThat(store.get(key2)).isEqualTo(mockTemplate2);
    assertThat(store.get(key3)).isEqualTo(mockTemplate1);
    assertThat(store.getCachedKeys()).hasSize(3);
  }

  @Test
  void shouldRemoveNonExistentKeyWithoutError() {
    // Given
    String nonExistentKey = "non-existent";

    // When & Then - should not throw exception
    store.remove(nonExistentKey);
    assertThat(store.containsKey(nonExistentKey)).isFalse();
  }

  @Test
  void shouldMaintainCacheAfterPartialRemoval() {
    // Given
    store.put("key1", mockTemplate1);
    store.put("key2", mockTemplate2);
    store.put("key3", mockTemplate1);

    // When
    store.remove("key2");

    // Then
    assertThat(store.getCachedKeys()).containsExactlyInAnyOrder("key1", "key3");
    assertThat(store.get("key1")).isEqualTo(mockTemplate1);
    assertThat(store.get("key2")).isNull();
    assertThat(store.get("key3")).isEqualTo(mockTemplate1);
  }
}
