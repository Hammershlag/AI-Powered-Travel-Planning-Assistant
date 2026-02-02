package com.travelaide.chat.history;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChatHistoryModelTest {

  @Test
  @DisplayName("Exhaustive branch testing for ChatDTO equals and hashCode")
  void testChatDTOExhaustive() {
    UUID id1 = UUID.randomUUID();
    UUID id2 = UUID.randomUUID();
    LocalDateTime now = LocalDateTime.now();
    List<ChatMessage> msgs = new ArrayList<>();

    ChatDTO base = new ChatDTO(id1, true, true, 5, now, msgs);

    // 1. Identity and basics
    assertEquals(base, base); // Identity: this == other
    assertNotEquals(base, null); // Null check
    assertNotEquals(base, "Not a DTO"); // Class check

    // 2. Field-by-field differences (covers branching in equals)
    assertNotEquals(base, new ChatDTO(id2, true, true, 5, now, msgs)); // Different ID
    assertNotEquals(base, new ChatDTO(id1, false, true, 5, now, msgs)); // Different finished
    assertNotEquals(
        base, new ChatDTO(id1, true, false, 5, now, msgs)); // Different itineraryGenerated
    assertNotEquals(base, new ChatDTO(id1, true, true, 10, now, msgs)); // Different count
    assertNotEquals(base, new ChatDTO(id1, true, true, 5, now.plusDays(1), msgs)); // Different time
    assertNotEquals(
        base, new ChatDTO(id1, true, true, 5, now, List.of(new ChatMessage()))); // Different msgs

    // 3. Null field branching
    ChatDTO nullFieldsA = new ChatDTO(null, false, false, 0, null, null);
    ChatDTO nullFieldsB = new ChatDTO(null, false, false, 0, null, null);
    assertEquals(nullFieldsA, nullFieldsB);
    assertNotEquals(nullFieldsA, base);

    // 4. HashCode consistency
    assertEquals(base.hashCode(), new ChatDTO(id1, true, true, 5, now, msgs).hashCode());
    assertNotEquals(base.hashCode(), nullFieldsA.hashCode());
  }

  @Test
  @DisplayName("Exhaustive branch testing for ChatInfoDTO equals and hashCode")
  void testChatInfoDTOExhaustive() {
    UUID id1 = UUID.randomUUID();
    LocalDateTime now = LocalDateTime.now();

    ChatInfoDTO base = new ChatInfoDTO(id1, true, true, 5, now);

    // Standard equals branching
    assertEquals(base, base);
    assertNotEquals(base, null);
    assertNotEquals(base, new Object());

    // Test every field to cover Lombok branches
    assertNotEquals(base, new ChatInfoDTO(UUID.randomUUID(), true, true, 5, now));
    assertNotEquals(base, new ChatInfoDTO(id1, false, true, 5, now));
    assertNotEquals(base, new ChatInfoDTO(id1, true, false, 5, now));
    assertNotEquals(base, new ChatInfoDTO(id1, true, true, 10, now));
    assertNotEquals(base, new ChatInfoDTO(id1, true, true, 5, now.plusSeconds(1)));

    // cover canEqual
    assertTrue(base.canEqual(new ChatInfoDTO()));
    assertFalse(base.canEqual(new Object()));
  }
}
