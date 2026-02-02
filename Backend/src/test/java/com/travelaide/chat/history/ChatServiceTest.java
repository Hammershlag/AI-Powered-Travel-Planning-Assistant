package com.travelaide.chat.history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelaide.user.CurrentUserService;
import com.travelaide.user.User;
import com.travelaide.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

  @Mock private ChatRepository chatRepository;
  @Mock private ChatMessageRepository chatMessageRepository;
  @Mock private UserRepository userRepository;
  @Mock private CurrentUserService currentUserService;
  @Mock private ObjectMapper objectMapper;
  @Mock private Clock clock;

  @InjectMocks private ChatService chatService;

  private final String userId = "user-123";
  private final UUID chatId = UUID.randomUUID();
  private User testUser;
  private Chat testChat;
  private final LocalDateTime FIXED_NOW = LocalDateTime.of(2025, 12, 23, 12, 0);

  @BeforeEach
  void setUp() {
    testUser = User.builder().id(userId).email("test@example.com").build();
    testChat = Chat.builder().id(chatId).user(testUser).messageCount(0).build();

    // Setup clock for consistent timestamping
    lenient().when(clock.instant()).thenReturn(Instant.parse("2025-12-23T12:00:00Z"));
    lenient().when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
  }

  @Test
  @DisplayName("createNewChat should persist a new chat for current user")
  void createNewChat_Success() {
    when(currentUserService.getId()).thenReturn(userId);
    when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
    when(chatRepository.save(any(Chat.class))).thenReturn(testChat);

    UUID result = chatService.createNewChat().getId();

    assertThat(result).isEqualTo(chatId);
    verify(chatRepository).save(argThat(chat -> chat.getUser().equals(testUser)));
  }

  @Test
  @DisplayName("createNewChat should throw exception if user is missing")
  void createNewChat_UserNotFound() {
    when(currentUserService.getId()).thenReturn(userId);
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> chatService.createNewChat())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("User not found");
  }

  @Test
  @DisplayName("addMessage should persist message and update chat metadata")
  void addMessage_Success() throws JsonProcessingException {
    String content = "Hello AI";
    String jsonContent = "{\"msg\":\"Hello AI\"}";
    when(chatRepository.findById(chatId)).thenReturn(Optional.of(testChat));
    when(objectMapper.writeValueAsString(content)).thenReturn(jsonContent);

    chatService.addMessage(chatId, MessageType.USER, content);

    // Verify message storage
    ArgumentCaptor<ChatMessage> messageCaptor = ArgumentCaptor.forClass(ChatMessage.class);
    verify(chatMessageRepository).save(messageCaptor.capture());
    assertThat(messageCaptor.getValue().getMessageJson()).isEqualTo(jsonContent);
    assertThat(messageCaptor.getValue().getType()).isEqualTo(MessageType.USER);

    // Verify chat update
    verify(chatRepository)
        .save(
            argThat(chat -> chat.getMessageCount() == 1 && chat.getUpdatedAt().equals(FIXED_NOW)));
  }

  @Test
  @DisplayName("addMessage should mark itineraryGenerated when MessageType is ITINERARY")
  void addMessage_SetsItineraryGenerated() throws JsonProcessingException {
    when(chatRepository.findById(chatId)).thenReturn(Optional.of(testChat));
    when(objectMapper.writeValueAsString(any())).thenReturn("{}");

    chatService.addMessage(chatId, MessageType.ITINERARY, "itinerary data");

    assertThat(testChat.isItineraryGenerated()).isTrue();
    verify(chatRepository).save(testChat);
  }

  @Test
  @DisplayName("addMessage should throw RuntimeException if JSON serialization fails")
  void addMessage_SerializationError() throws JsonProcessingException {
    when(chatRepository.findById(chatId)).thenReturn(Optional.of(testChat));
    when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("error") {});

    assertThatThrownBy(() -> chatService.addMessage(chatId, MessageType.USER, "data"))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("Failed to serialize message to JSON");
  }

  @Test
  @DisplayName("getChatDto should map chat entity to DTO correctly")
  void getChatDto_Success() {
    testChat.setFinished(true);
    testChat.setMessageCount(5);
    testChat.setMessages(List.of(new ChatMessage()));
    when(chatRepository.findById(chatId)).thenReturn(Optional.of(testChat));

    ChatDTO dto = chatService.getChatDto(chatId);

    assertThat(dto.getId()).isEqualTo(chatId);
    assertThat(dto.isFinished()).isTrue();
    assertThat(dto.getMessageCount()).isEqualTo(5);
    assertThat(dto.getMessages()).hasSize(1);
  }

  @Test
  @DisplayName("getAllUserChats should return list of ChatInfoDTOs for user")
  void getAllUserChats_Success() {
    when(currentUserService.getId()).thenReturn(userId);
    when(chatRepository.findAllByUserIdOrderByUpdatedAtDesc(userId)).thenReturn(List.of(testChat));

    List<ChatInfoDTO> result = chatService.getAllUserChats();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getId()).isEqualTo(chatId);
  }

  @Test
  @DisplayName("endChat should update status and timestamps")
  void endChat_Success() {
    when(chatRepository.findById(chatId)).thenReturn(Optional.of(testChat));

    chatService.endChat(chatId);

    assertThat(testChat.isFinished()).isTrue();
    assertThat(testChat.getFinishedAt()).isEqualTo(FIXED_NOW);
    verify(chatRepository).save(testChat);
  }

  @Test
  @DisplayName("isChatFinished should return true if chat doesn't exist")
  void isChatFinished_MissingChatReturnsTrue() {
    when(chatRepository.findById(chatId)).thenReturn(Optional.empty());

    boolean result = chatService.isChatFinished(chatId);

    assertThat(result).isTrue();
  }

  @Test
  @DisplayName("endChat should handle missing chat gracefully")
  void endChat_NotFound() {
    UUID chatId = UUID.randomUUID();
    when(chatRepository.findById(chatId)).thenReturn(java.util.Optional.empty());

    // Should not throw exception or call save
    assertDoesNotThrow(() -> chatService.endChat(chatId));
    verify(chatRepository, never()).save(any());
  }

  @Test
  @DisplayName("addMessage should keep itineraryGenerated true if it was already true")
  void addMessage_MaintainsItineraryGenerated() {
    // Set existing state to true
    testChat.setItineraryGenerated(true);
    when(chatRepository.findById(chatId)).thenReturn(java.util.Optional.of(testChat));
    try {
      when(objectMapper.writeValueAsString(any())).thenReturn("{}");
    } catch (Exception ignored) {
    }

    // Add a normal message (not an itinerary)
    chatService.addMessage(chatId, MessageType.USER, "just text");

    assertTrue(testChat.isItineraryGenerated());
    verify(chatRepository).save(testChat);
  }
}
