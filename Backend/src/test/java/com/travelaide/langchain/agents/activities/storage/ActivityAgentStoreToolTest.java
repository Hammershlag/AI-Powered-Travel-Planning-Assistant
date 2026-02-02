package com.travelaide.langchain.agents.activities.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import dev.langchain4j.agent.tool.ToolSpecification;
import java.util.Collections;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActivityAgentStoreToolTest {

  @Mock private ActivityAgentStore activityAgentStore;

  @InjectMocks private ActivityAgentStoreTool tool;

  private final String conversationId = "conversationId";

  @Test
  void shouldReturnCorrectToolSpecification() {
    // When
    ToolSpecification spec = tool.toSpecification();

    // Then
    assertThat(spec).isNotNull();
    assertThat(spec.name()).isEqualTo("attractionAgentNames");
    assertThat(spec.description())
        .isEqualTo("Returns an array with the names of all cached attraction agents in the system");
    assertThat(spec.parameters()).isNotNull();
  }

  @Test
  void shouldExecuteAndReturnCachedKeys() {
    // Given
    Set<String> cachedKeys = Set.of("agent1", "agent2", "agent3");
    when(activityAgentStore.getCachedKeys()).thenReturn(cachedKeys);

    // When
    String result = tool.execute("{}", conversationId);

    // Then
    assertThat(result).isEqualTo(cachedKeys.toString());
    verify(activityAgentStore, times(1)).getCachedKeys();
  }

  @Test
  void shouldExecuteAndReturnEmptySetWhenNoCachedKeys() {
    // Given
    Set<String> emptyKeys = Collections.emptySet();
    when(activityAgentStore.getCachedKeys()).thenReturn(emptyKeys);

    // When
    String result = tool.execute("{}", conversationId);

    // Then
    assertThat(result).isEqualTo("[]");
    verify(activityAgentStore, times(1)).getCachedKeys();
  }

  @Test
  void shouldExecuteWithNullArgumentsJson() {
    // Given
    Set<String> cachedKeys = Set.of("agent1");
    when(activityAgentStore.getCachedKeys()).thenReturn(cachedKeys);

    // When
    String result = tool.execute(null, conversationId);

    // Then
    assertThat(result).isEqualTo(cachedKeys.toString());
    verify(activityAgentStore, times(1)).getCachedKeys();
  }

  @Test
  void shouldExecuteWithEmptyArgumentsJson() {
    // Given
    Set<String> cachedKeys = Set.of("agent1", "agent2");
    when(activityAgentStore.getCachedKeys()).thenReturn(cachedKeys);

    // When
    String result = tool.execute("", conversationId);

    // Then
    assertThat(result).isEqualTo(cachedKeys.toString());
    verify(activityAgentStore, times(1)).getCachedKeys();
  }

  @Test
  void shouldExecuteWithAnyArgumentsJson() {
    // Given
    Set<String> cachedKeys = Set.of("agent1");
    when(activityAgentStore.getCachedKeys()).thenReturn(cachedKeys);
    String arbitraryJson = "{\"someKey\": \"someValue\"}";

    // When
    String result = tool.execute(arbitraryJson, conversationId);

    // Then
    assertThat(result).isEqualTo(cachedKeys.toString());
    verify(activityAgentStore, times(1)).getCachedKeys();
  }

  @Test
  void shouldExecuteMultipleTimes() {
    // Given
    Set<String> cachedKeys1 = Set.of("agent1", "agent2");
    Set<String> cachedKeys2 = Set.of("agent3", "agent4", "agent5");

    when(activityAgentStore.getCachedKeys()).thenReturn(cachedKeys1).thenReturn(cachedKeys2);

    // When
    String result1 = tool.execute("{}", conversationId);
    String result2 = tool.execute("{}", conversationId);

    // Then
    assertThat(result1).isEqualTo(cachedKeys1.toString());
    assertThat(result2).isEqualTo(cachedKeys2.toString());
    verify(activityAgentStore, times(2)).getCachedKeys();
  }

  @Test
  void shouldReturnSingleAgentKey() {
    // Given
    Set<String> singleKey = Set.of("singleAgent");
    when(activityAgentStore.getCachedKeys()).thenReturn(singleKey);

    // When
    String result = tool.execute("{}", conversationId);

    // Then
    assertThat(result).isEqualTo("[singleAgent]");
    verify(activityAgentStore, times(1)).getCachedKeys();
  }

  @Test
  void shouldHandleLargeNumberOfCachedKeys() {
    // Given
    Set<String> manyKeys =
        Set.of(
            "agent1", "agent2", "agent3", "agent4", "agent5", "agent6", "agent7", "agent8",
            "agent9", "agent10");
    when(activityAgentStore.getCachedKeys()).thenReturn(manyKeys);

    // When
    String result = tool.execute("{}", conversationId);

    // Then
    assertThat(result).isNotEmpty();
    assertThat(result).contains("agent1");
    assertThat(result).contains("agent10");
    verify(activityAgentStore, times(1)).getCachedKeys();
  }

  @Test
  void shouldNotModifyStoreWhenExecuting() {
    // Given
    Set<String> cachedKeys = Set.of("agent1", "agent2");
    when(activityAgentStore.getCachedKeys()).thenReturn(cachedKeys);

    // When
    tool.execute("{}", conversationId);

    // Then
    verify(activityAgentStore, times(1)).getCachedKeys();
    verify(activityAgentStore, never()).put(anyString(), any());
    verify(activityAgentStore, never()).remove(anyString());
    verifyNoMoreInteractions(activityAgentStore);
  }
}
