package com.travelaide.chat.history;

import com.travelaide.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "chats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Chat {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("createdAt ASC")
  private List<ChatMessage> messages = new ArrayList<>();

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @Column(name = "is_finished")
  private boolean finished;

  @Column(name = "finished_at")
  private LocalDateTime finishedAt;

  @Column(name = "itinerary_generated")
  private boolean itineraryGenerated;

  @Column(name = "message_count")
  private int messageCount;

  @Transient private boolean isNew;

  @PrePersist
  protected void onCreate() {
    this.createdAt = LocalDateTime.now();
    this.finished = false;
  }
}
