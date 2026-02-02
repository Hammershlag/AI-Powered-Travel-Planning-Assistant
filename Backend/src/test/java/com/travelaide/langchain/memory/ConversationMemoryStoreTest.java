package com.travelaide.langchain.memory;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.langchain.agents.memory.ConversationMemoryStore;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConversationMemoryStoreTest {

  private ConversationMemoryStore store;
  private Object memoryId;
  private List<ChatMessage> testMessages;

  @BeforeEach
  void setUp() {
    store = new ConversationMemoryStore();
    memoryId = "test-session-123";

    // Create test messages using LangChain4j message types
    testMessages = new ArrayList<>();
    testMessages.add(UserMessage.from("Hello"));
    testMessages.add(AiMessage.from("Hi there!"));
  }

  @Test
  @DisplayName("Should return empty list when memory ID doesn't exist")
  void getMessages_whenMemoryIdNotExists_returnsEmptyList() {
    // When
    List<ChatMessage> messages = store.getMessages("non-existent-id");

    // Then
    assertNotNull(messages);
    assertTrue(messages.isEmpty());
  }

  @Test
  @DisplayName("Should store and retrieve messages correctly")
  void updateMessages_shouldStoreAndRetrieveMessages() {
    // When
    store.updateMessages(memoryId, testMessages);
    List<ChatMessage> retrievedMessages = store.getMessages(memoryId);

    // Then
    assertNotNull(retrievedMessages);
    assertEquals(testMessages.size(), retrievedMessages.size());
    assertEquals(testMessages, retrievedMessages);
  }

  @Test
  @DisplayName("Should update existing messages")
  void updateMessages_shouldOverwriteExistingMessages() {
    // Given
    store.updateMessages(memoryId, testMessages);

    List<ChatMessage> newMessages = new ArrayList<>();
    newMessages.add(UserMessage.from("Updated message"));

    // When
    store.updateMessages(memoryId, newMessages);
    List<ChatMessage> retrievedMessages = store.getMessages(memoryId);

    // Then
    assertEquals(1, retrievedMessages.size());
    assertTrue(retrievedMessages.get(0) instanceof UserMessage);
    assertEquals("Updated message", ((UserMessage) retrievedMessages.get(0)).singleText());
  }

  @Test
  @DisplayName("Should delete messages for given memory ID")
  void deleteMessages_shouldRemoveMessages() {
    // Given
    store.updateMessages(memoryId, testMessages);

    // When
    store.deleteMessages(memoryId);
    List<ChatMessage> retrievedMessages = store.getMessages(memoryId);

    // Then
    assertTrue(retrievedMessages.isEmpty());
  }

  @Test
  @DisplayName("Should handle multiple memory IDs independently")
  void shouldHandleMultipleMemoryIds() {
    // Given
    Object memoryId1 = "session-1";
    Object memoryId2 = "session-2";

    List<ChatMessage> messages1 = List.of(UserMessage.from("Message 1"));
    List<ChatMessage> messages2 = List.of(UserMessage.from("Message 2"));

    // When
    store.updateMessages(memoryId1, messages1);
    store.updateMessages(memoryId2, messages2);

    // Then
    assertEquals(messages1, store.getMessages(memoryId1));
    assertEquals(messages2, store.getMessages(memoryId2));
  }

  @Test
  @DisplayName("Should throw NullPointerException for null memory ID")
  void shouldThrowExceptionForNullMemoryId() {
    // When & Then
    assertThrows(
        NullPointerException.class,
        () -> {
          store.updateMessages(null, testMessages);
        });

    assertThrows(
        NullPointerException.class,
        () -> {
          store.getMessages(null);
        });
  }

  @Test
  @DisplayName("Should be thread-safe with concurrent access")
  void shouldBeThreadSafe() throws InterruptedException {
    // Given
    int threadCount = 10;
    Thread[] threads = new Thread[threadCount];

    // When
    for (int i = 0; i < threadCount; i++) {
      final int index = i;
      threads[i] =
          new Thread(
              () -> {
                Object id = "thread-" + index;
                List<ChatMessage> messages =
                    List.of(UserMessage.from("Message from thread " + index));
                store.updateMessages(id, messages);
              });
      threads[i].start();
    }

    for (Thread thread : threads) {
      thread.join();
    }

    // Then
    for (int i = 0; i < threadCount; i++) {
      Object id = "thread-" + i;
      List<ChatMessage> messages = store.getMessages(id);
      assertFalse(messages.isEmpty());
      assertEquals("Message from thread " + i, ((UserMessage) messages.get(0)).singleText());
    }
  }

  @Test
  @DisplayName("Should handle empty message list")
  void shouldHandleEmptyMessageList() {
    // Given
    List<ChatMessage> emptyList = new ArrayList<>();

    // When
    store.updateMessages(memoryId, emptyList);
    List<ChatMessage> retrieved = store.getMessages(memoryId);

    // Then
    assertNotNull(retrieved);
    assertTrue(retrieved.isEmpty());
  }

  @Test
  @DisplayName("Should handle different message types")
  void shouldHandleDifferentMessageTypes() {
    // Given
    List<ChatMessage> mixedMessages = new ArrayList<>();
    mixedMessages.add(SystemMessage.from("System initialization"));
    mixedMessages.add(UserMessage.from("User question"));
    mixedMessages.add(AiMessage.from("AI response"));

    // When
    store.updateMessages(memoryId, mixedMessages);
    List<ChatMessage> retrieved = store.getMessages(memoryId);

    // Then
    assertEquals(3, retrieved.size());
    assertTrue(retrieved.get(0) instanceof SystemMessage);
    assertTrue(retrieved.get(1) instanceof UserMessage);
    assertTrue(retrieved.get(2) instanceof AiMessage);
    assertEquals("System initialization", ((SystemMessage) retrieved.get(0)).text());
    assertEquals("User question", ((UserMessage) retrieved.get(1)).singleText());
    assertEquals("AI response", ((AiMessage) retrieved.get(2)).text());
  }
}
