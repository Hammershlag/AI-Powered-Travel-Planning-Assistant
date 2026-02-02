package com.travelaide.chat.history;

import static org.assertj.core.api.Assertions.assertThat;

import com.travelaide.user.User;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatModelTest {

  @Test
  @DisplayName("Verify Chat Entity and its Builder")
  void testChatEntity() {
    UUID id = UUID.randomUUID();
    User user = new User("user-1", "test@test.com");
    LocalDateTime now = LocalDateTime.now();
    List<ChatMessage> messages = new ArrayList<>();

    Chat chat =
        Chat.builder()
            .id(id)
            .user(user)
            .messages(messages)
            .createdAt(now)
            .updatedAt(now)
            .finished(true)
            .finishedAt(now)
            .itineraryGenerated(true)
            .messageCount(10)
            .build();

    // Exercise Getters
    assertThat(chat.getId()).isEqualTo(id);
    assertThat(chat.getUser()).isEqualTo(user);
    assertThat(chat.getMessages()).isEqualTo(messages);
    assertThat(chat.getCreatedAt()).isEqualTo(now);
    assertThat(chat.getUpdatedAt()).isEqualTo(now);
    assertThat(chat.isFinished()).isTrue();
    assertThat(chat.getFinishedAt()).isEqualTo(now);
    assertThat(chat.isItineraryGenerated()).isTrue();
    assertThat(chat.getMessageCount()).isEqualTo(10);

    // Exercise Setters
    chat.setFinished(false);
    assertThat(chat.isFinished()).isFalse();

    // Exercise No-Args Constructor
    assertThat(new Chat()).isNotNull();
  }

  @Test
  @DisplayName("Verify ChatMessage Entity and its Builder")
  void testChatMessageEntity() {
    UUID id = UUID.randomUUID();
    Chat chat = new Chat();
    LocalDateTime now = LocalDateTime.now();

    ChatMessage message =
        ChatMessage.builder()
            .id(id)
            .chat(chat)
            .type(MessageType.USER)
            .messageJson("{}")
            .createdAt(now)
            .build();

    assertThat(message.getId()).isEqualTo(id);
    assertThat(message.getChat()).isEqualTo(chat);
    assertThat(message.getType()).isEqualTo(MessageType.USER);
    assertThat(message.getMessageJson()).isEqualTo("{}");
    assertThat(message.getCreatedAt()).isEqualTo(now);

    message.setType(MessageType.ASSISTANT);
    assertThat(message.getType()).isEqualTo(MessageType.ASSISTANT);

    assertThat(new ChatMessage()).isNotNull();
  }

  @Test
  @DisplayName("Verify ChatDTO and ChatInfoDTO builders/getters")
  void testDTOs() {
    UUID id = UUID.randomUUID();
    LocalDateTime now = LocalDateTime.now();

    ChatDTO chatDto =
        ChatDTO.builder()
            .id(id)
            .finished(true)
            .itineraryGenerated(false)
            .messageCount(5)
            .updatedAt(now)
            .messages(List.of())
            .build();

    assertThat(chatDto.getId()).isEqualTo(id);
    assertThat(chatDto.isFinished()).isTrue();
    assertThat(chatDto.getMessageCount()).isEqualTo(5);

    ChatInfoDTO infoDto =
        ChatInfoDTO.builder()
            .id(id)
            .finished(false)
            .itineraryGenerated(true)
            .messageCount(1)
            .updatedAt(now)
            .build();

    assertThat(infoDto.getId()).isEqualTo(id);
    assertThat(infoDto.isItineraryGenerated()).isTrue();

    assertThat(new ChatDTO()).isNotNull();
    assertThat(new ChatInfoDTO()).isNotNull();
  }
}
