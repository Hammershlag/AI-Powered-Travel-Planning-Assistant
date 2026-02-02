package com.travelaide.chat.history;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatMessageTest {

  @Test
  @DisplayName("Exhaustive test for ChatMessage @Getter, @Setter, @Builder and constructors")
  void testChatMessageBoilerplate() {
    UUID id = UUID.randomUUID();
    Chat chat = new Chat();
    MessageType type = MessageType.USER;
    String json = "{\"text\": \"Hello World\"}";
    LocalDateTime now = LocalDateTime.now();

    // 1. Exercise @Builder and @AllArgsConstructor
    ChatMessage message =
        ChatMessage.builder().id(id).chat(chat).type(type).messageJson(json).createdAt(now).build();

    // 2. Exercise @Getter
    assertEquals(id, message.getId());
    assertEquals(chat, message.getChat());
    assertEquals(type, message.getType());
    assertEquals(json, message.getMessageJson());
    assertEquals(now, message.getCreatedAt());

    // 3. Exercise @Setter and @NoArgsConstructor
    ChatMessage message2 = new ChatMessage();
    message2.setId(id);
    message2.setChat(chat);
    message2.setType(MessageType.ASSISTANT);
    message2.setMessageJson("{}");
    message2.setCreatedAt(now);

    assertEquals(MessageType.ASSISTANT, message2.getType());
    assertEquals("{}", message2.getMessageJson());

    // 4. Exercise @PrePersist onCreate hook
    ChatMessage lifecycleMessage = new ChatMessage();
    lifecycleMessage.onCreate(); // Manually trigger the JPA lifecycle method

    assertNotNull(lifecycleMessage.getCreatedAt());
  }
}
