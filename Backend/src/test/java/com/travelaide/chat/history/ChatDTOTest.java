package com.travelaide.chat.history;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatDTOTest {

  @Test
  @DisplayName("Exhaustive test for ChatDTO @Data and @Builder to reach 100% coverage")
  void testChatDTOBoilerplate() {
    UUID id1 = UUID.randomUUID();
    UUID id2 = UUID.randomUUID();
    LocalDateTime now = LocalDateTime.now();
    List<ChatMessage> messages = new ArrayList<>();

    // 1. Exercise All Builder Methods [@Builder]
    ChatDTO dto1 =
        ChatDTO.builder()
            .id(id1)
            .finished(true)
            .itineraryGenerated(true)
            .messageCount(5)
            .updatedAt(now)
            .messages(messages)
            .build();

    // 2. Exercise All Setters and Getters [@Data]
    ChatDTO dto2 = new ChatDTO();
    dto2.setId(id1);
    dto2.setFinished(true);
    dto2.setItineraryGenerated(true);
    dto2.setMessageCount(5);
    dto2.setUpdatedAt(now);
    dto2.setMessages(messages);

    // Verification of Getters
    assertEquals(id1, dto2.getId());
    assertTrue(dto2.isFinished());
    assertTrue(dto2.isItineraryGenerated());
    assertEquals(5, dto2.getMessageCount());
    assertEquals(now, dto2.getUpdatedAt());
    assertEquals(messages, dto2.getMessages());

    // 3. Exercise Exhaustive equals() and hashCode() Branches [@Data]
    // Same object identity
    assertEquals(dto1, dto1);

    // Equal objects
    assertEquals(dto1, dto2);
    assertEquals(dto1.hashCode(), dto2.hashCode());

    // Null and different class checks (crucial for branch coverage)
    assertNotEquals(dto1, null);
    assertNotEquals(dto1, "NotADTO");

    // Field-by-field differences for branch coverage
    assertNotEquals(dto1, ChatDTO.builder().id(id2).build());
    assertNotEquals(dto1, ChatDTO.builder().id(id1).finished(false).build());
    assertNotEquals(
        dto1, ChatDTO.builder().id(id1).finished(true).itineraryGenerated(false).build());
    assertNotEquals(
        dto1,
        ChatDTO.builder().id(id1).finished(true).itineraryGenerated(true).messageCount(0).build());
    assertNotEquals(
        dto1,
        ChatDTO.builder()
            .id(id1)
            .finished(true)
            .itineraryGenerated(true)
            .messageCount(5)
            .updatedAt(now.plusDays(1))
            .build());
    assertNotEquals(
        dto1,
        ChatDTO.builder()
            .id(id1)
            .finished(true)
            .itineraryGenerated(true)
            .messageCount(5)
            .updatedAt(now)
            .messages(List.of(new ChatMessage()))
            .build());

    // canEqual check (Lombok specific)
    assertTrue(dto1.canEqual(dto2));
    assertFalse(dto1.canEqual(new Object()));

    // 4. Exercise toString() [@Data]
    String toStringResult = dto1.toString();
    assertNotNull(toStringResult);
    assertTrue(toStringResult.contains(id1.toString()));
    assertTrue(toStringResult.contains("finished=true"));
  }
}
