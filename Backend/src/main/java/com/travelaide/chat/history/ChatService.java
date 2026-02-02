package com.travelaide.chat.history;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelaide.user.CurrentUserService;
import com.travelaide.user.User;
import com.travelaide.user.UserRepository;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@CustomLog
@Service
@RequiredArgsConstructor
public class ChatService {

  private final ChatRepository chatRepository;
  private final ChatMessageRepository chatMessageRepository;
  private final UserRepository userRepository;
  private final CurrentUserService currentUserService;
  private final ObjectMapper objectMapper;
  private final Clock clock;

  @Transactional
  public Chat createNewChat() {
    String userId = currentUserService.getId();

    Optional<Chat> existingEmptyChat = chatRepository.findFirstByUserIdAndMessageCount(userId, 0);

    if (existingEmptyChat.isPresent()) {
      log.info(
          "Found existing empty chat session for user: {}. Reusing ID: {}",
          userId,
          existingEmptyChat.get().getId());
      var chat = existingEmptyChat.get();
      chat.setNew(false);
      return chat;
    }

    log.info("Starting a new chat session for user: {}", userId);
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

    Chat chat =
        Chat.builder()
            .user(user)
            .messageCount(0)
            .isNew(true)
            .build();

    return chatRepository.save(chat);
  }

  public boolean isOwner(UUID chatId) {
    String userId = currentUserService.getId();
    return chatRepository
        .findById(chatId)
        .map(chat -> chat.getUser().getId().equals(userId))
        .orElse(false);
  }

  @Transactional
  public void addMessage(UUID chatId, MessageType type, Object messageContent) {
    Chat chat =
        chatRepository
            .findById(chatId)
            .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));

    try {
      String contentClass = messageContent != null ? messageContent.getClass().getName() : null;

      String jsonValue = objectMapper.writeValueAsString(messageContent);

      ChatMessage message =
          ChatMessage.builder()
              .chat(chat)
              .type(type)
              .contentClass(contentClass)
              .messageJson(jsonValue)
              .build();

      chatMessageRepository.save(message);

      chat.setUpdatedAt(LocalDateTime.now(clock));
      chat.setMessageCount(chat.getMessageCount() + 1);
      chat.setItineraryGenerated(MessageType.ITINERARY.equals(type) || chat.isItineraryGenerated());
      chatRepository.save(chat);
    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
      throw new RuntimeException("Failed to serialize message to JSON", e);
    }
  }

  @Transactional(readOnly = true)
  public ChatDTO getChatDto(UUID chatId) {
    log.info("Fetching chat history for session: {}", chatId);
    Chat chat =
        chatRepository
            .findById(chatId)
            .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));

    chat.getMessages().forEach(this::hydrateMessageContent);

    return ChatDTO.builder()
        .id(chat.getId())
        .finished(chat.isFinished())
        .itineraryGenerated(chat.isItineraryGenerated())
        .messageCount(chat.getMessageCount())
        .updatedAt(chat.getUpdatedAt())
        .messages(chat.getMessages())
        .build();
  }

  private void hydrateMessageContent(ChatMessage message) {
    try {
      if (message.getMessageJson() == null) {
        return;
      }

      if (message.getContentClass() != null && !message.getContentClass().isEmpty()) {
        Class<?> clazz = Class.forName(message.getContentClass());
        Object content = objectMapper.readValue(message.getMessageJson(), clazz);

        if (content instanceof String strContent) {
          String trimmed = strContent.trim();
          if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            try {
              JsonNode node = objectMapper.readTree(trimmed);
              message.setContent(node);
              return;
            } catch (Exception ignored) {
              // Not valid JSON, fallback to returning it as a normal String
            }
          }
        }

        message.setContent(content);
      } else {
        JsonNode node = objectMapper.readTree(message.getMessageJson());
        message.setContent(node);
      }
    } catch (Exception e) {
      log.warn(
          "Failed to hydrate message content for message {}: {}", message.getId(), e.getMessage());
      message.setContent(message.getMessageJson());
    }
  }

  @Transactional(readOnly = true)
  public List<ChatInfoDTO> getAllUserChats() {
    var userId = currentUserService.getId();
    log.info("Fetching all chat sessions for user: {}", userId);
    return chatRepository.findAllByUserIdOrderByUpdatedAtDesc(userId).stream()
        .map(
            chat ->
                ChatInfoDTO.builder()
                    .id(chat.getId())
                    .finished(chat.isFinished())
                    .itineraryGenerated(chat.isItineraryGenerated())
                    .messageCount(chat.getMessageCount())
                    .updatedAt(chat.getUpdatedAt())
                    .build())
        .toList();
  }

  @Transactional
  public void endChat(UUID chatId) {
    log.info("Ending chat session: {}", chatId);

    chatRepository
        .findById(chatId)
        .ifPresent(
            chat -> {
              chat.setFinished(true);
              chat.setFinishedAt(LocalDateTime.now(clock));
              chat.setUpdatedAt(LocalDateTime.now(clock));
              chatRepository.save(chat);
            });
  }

  @Transactional(readOnly = true)
  public boolean isChatFinished(UUID chatId) {
    return chatRepository.findById(chatId).map(Chat::isFinished).orElse(true);
  }
}
