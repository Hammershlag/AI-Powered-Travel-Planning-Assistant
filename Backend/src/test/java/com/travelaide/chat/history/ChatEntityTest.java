package com.travelaide.chat.history;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.user.User;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatEntityTest {

  @Test
  @DisplayName("Test Chat entity Builder and PrePersist logic")
  void testChatEntity() {
    User user = User.builder().id("user1").build();
    Chat chat = Chat.builder().id(UUID.randomUUID()).user(user).messages(new ArrayList<>()).build();

    // Exercise PrePersist
    // Since we can't easily trigger JPA lifecycle in a unit test, we call it manually
    // to cover the instruction
    chat.onCreate();

    assertNotNull(chat.getCreatedAt());
    assertFalse(chat.isFinished());
    assertNotNull(chat.getUser());
  }

  @Test
  @DisplayName("Test ChatMessage entity and Type mapping")
  void testChatMessageEntity() {
    Chat chat = new Chat();
    ChatMessage message =
        ChatMessage.builder()
            .id(UUID.randomUUID())
            .chat(chat)
            .type(MessageType.USER)
            .messageJson("{\"text\": \"hello\"}")
            .build();

    message.onCreate(); // Manual PrePersist trigger

    assertEquals(MessageType.USER, message.getType());
    assertNotNull(message.getCreatedAt());
    assertEquals(chat, message.getChat());
  }

  @Test
  @DisplayName("Exhaustive test for Chat entity builder and JPA lifecycle hooks")
  void testChatBoilerplate() {
    UUID id = UUID.randomUUID();
    User user = User.builder().id("user-123").email("test@example.com").build();
    List<ChatMessage> messages = new ArrayList<>();
    LocalDateTime manualTime = LocalDateTime.of(2025, 12, 23, 10, 0);

    // 1. Exercise Builder and AllArgs Constructor
    Chat chat =
        Chat.builder()
            .id(id)
            .user(user)
            .messages(messages)
            .createdAt(manualTime)
            .updatedAt(manualTime)
            .finished(true)
            .finishedAt(manualTime)
            .itineraryGenerated(true)
            .messageCount(10)
            .build();

    // 2. Exercise Getters
    assertEquals(id, chat.getId());
    assertEquals(user, chat.getUser());
    assertEquals(messages, chat.getMessages());
    assertEquals(manualTime, chat.getCreatedAt());
    assertEquals(manualTime, chat.getUpdatedAt());
    assertTrue(chat.isFinished());
    assertEquals(manualTime, chat.getFinishedAt());
    assertTrue(chat.isItineraryGenerated());
    assertEquals(10, chat.getMessageCount());

    // 3. Exercise Setters and NoArgs Constructor
    Chat chat2 = new Chat();
    chat2.setId(id);
    chat2.setUser(user);
    chat2.setMessages(messages);
    chat2.setCreatedAt(manualTime);
    chat2.setUpdatedAt(manualTime);
    chat2.setFinished(false);
    chat2.setFinishedAt(null);
    chat2.setItineraryGenerated(false);
    chat2.setMessageCount(0);

    assertFalse(chat2.isFinished());
    assertEquals(0, chat2.getMessageCount());

    // 4. Exercise @PrePersist onCreate hook
    Chat chatLifecycle = new Chat();
    // Manually trigger the method as JUnit doesn't run JPA lifecycle by default
    chatLifecycle.onCreate();

    assertNotNull(chatLifecycle.getCreatedAt());
    assertFalse(chatLifecycle.isFinished());
  }
}
