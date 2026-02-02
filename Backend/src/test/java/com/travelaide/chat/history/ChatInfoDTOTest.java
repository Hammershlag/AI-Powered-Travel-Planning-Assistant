package com.travelaide.chat.history;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatInfoDTOTest {

  @Test
  @DisplayName("Exhaustive test for ChatInfoDTO @Data and @Builder to reach 100% coverage")
  void testChatInfoDTOBoilerplate() {
    UUID id1 = UUID.randomUUID();
    UUID id2 = UUID.randomUUID();
    LocalDateTime now = LocalDateTime.now();

    // 1. Exercise All Builder Methods [@Builder]
    ChatInfoDTO dto1 =
        ChatInfoDTO.builder()
            .id(id1)
            .finished(true)
            .itineraryGenerated(true)
            .messageCount(10)
            .updatedAt(now)
            .build();

    // 2. Exercise All Setters and Getters [@Data]
    ChatInfoDTO dto2 = new ChatInfoDTO();
    dto2.setId(id1);
    dto2.setFinished(true);
    dto2.setItineraryGenerated(true);
    dto2.setMessageCount(10);
    dto2.setUpdatedAt(now);

    // Verification of Getters
    assertEquals(id1, dto2.getId());
    assertTrue(dto2.isFinished());
    assertTrue(dto2.isItineraryGenerated());
    assertEquals(10, dto2.getMessageCount());
    assertEquals(now, dto2.getUpdatedAt());

    // 3. Exercise Exhaustive equals() and hashCode() Branches [@Data]
    // Same object identity
    assertEquals(dto1, dto1);

    // Equal objects
    assertEquals(dto1, dto2);
    assertEquals(dto1.hashCode(), dto2.hashCode());

    // Null and different class checks (crucial for branch coverage)
    assertNotEquals(dto1, null);
    assertNotEquals(dto1, "NotAInfoDTO");

    // Field-by-field differences for branch coverage
    assertNotEquals(dto1, ChatInfoDTO.builder().id(id2).build());
    assertNotEquals(dto1, ChatInfoDTO.builder().id(id1).finished(false).build());
    assertNotEquals(
        dto1, ChatInfoDTO.builder().id(id1).finished(true).itineraryGenerated(false).build());
    assertNotEquals(
        dto1,
        ChatInfoDTO.builder()
            .id(id1)
            .finished(true)
            .itineraryGenerated(true)
            .messageCount(0)
            .build());
    assertNotEquals(
        dto1,
        ChatInfoDTO.builder()
            .id(id1)
            .finished(true)
            .itineraryGenerated(true)
            .messageCount(10)
            .updatedAt(now.plusDays(1))
            .build());

    // canEqual check (Lombok specific)
    assertTrue(dto1.canEqual(dto2));
    assertFalse(dto1.canEqual(new Object()));

    // 4. Exercise toString() [@Data]
    String toStringResult = dto1.toString();
    assertNotNull(toStringResult);
    assertTrue(toStringResult.contains(id1.toString()));
    assertTrue(toStringResult.contains("messageCount=10"));
  }
}
