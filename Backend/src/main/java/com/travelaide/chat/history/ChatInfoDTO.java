package com.travelaide.chat.history;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatInfoDTO {
  private UUID id;
  private boolean finished;
  private boolean itineraryGenerated;
  private int messageCount;
  private LocalDateTime updatedAt;
}
