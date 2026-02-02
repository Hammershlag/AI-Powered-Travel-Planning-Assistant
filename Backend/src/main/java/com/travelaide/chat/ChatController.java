package com.travelaide.chat;

import com.travelaide.chat.history.*;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import com.travelaide.langchain.graphs.main.MainGraph;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.user.CurrentUserService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.RunnableConfig;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CustomLog
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatController {
  private final CompiledGraph<MainGraph.MainState> mainGraph;
  private final ChatService chatService;
  private final ExecutorService graphExecutorService;
  private final NodeInformationStore nodeInformationStore;
  private final ChatInitializationService chatInitializationService;
  private final CurrentUserService currentUserService;

  @PostMapping("/new")
  @PreAuthorize("@permissionEvaluator.hasAnyRole('CHAT')")
  public ResponseEntity<String> newChat() {
    var chat = chatService.createNewChat();
    nodeInformationStore.clearNodeInformationForUser();

    if (chat.isNew()) {
      var user = currentUserService.getCurrentUser();
      chatInitializationService.generateWelcomeMessage(chat.getId(), user);
    }

    return ResponseEntity.ok(chat.getId().toString());
  }

  @SneakyThrows
  @PostMapping("/{conversationId}")
  @PreAuthorize("@permissionEvaluator.hasAnyRole('CHAT')")
  public ResponseEntity<Object> chat(
      @PathVariable String conversationId, @RequestBody String prompt) {
    UUID conversationUuid;
    try {
      conversationUuid = UUID.fromString(conversationId);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid UUID format provided.");
    }
    if (!chatService.isOwner(conversationUuid)) {
      throw new AuthenticationException("You do not have access to this chat.");
    }

    log.info("Received chat prompt for session {}: {}", conversationUuid, prompt);

    if (chatService.isChatFinished(conversationUuid)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body("This conversation has ended. Please start a new chat.");
    }

    chatService.addMessage(conversationUuid, MessageType.USER, prompt);

    RunnableConfig config = RunnableConfig.builder().threadId(conversationId).build();
    Map<String, Object> initialData =
        Map.of(
            MainGraph.MainState.USER_INPUT_KEY,
            List.of(prompt),
            MainGraph.MainState.CONVERSATION_ID_KEY,
            List.of(conversationUuid.toString()));
    var mainState = mainGraph.invoke(initialData, config).orElseThrow();
    Object response = mainState.getFinalResponse();

    var responseMessageType =
        mainState.isAssistantDone() ? MessageType.ITINERARY : MessageType.ASSISTANT;

    chatService.addMessage(conversationUuid, responseMessageType, response);

    return ResponseEntity.ok(response);
  }

  @SneakyThrows
  @PostMapping("/{conversationId}/end")
  @PreAuthorize("@permissionEvaluator.hasAnyRole('CHAT')")
  public ResponseEntity<Void> endChat(@PathVariable String conversationId) {
    UUID conversationUuid;
    try {
      conversationUuid = UUID.fromString(conversationId);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
    if (!chatService.isOwner(conversationUuid)) {
      throw new AuthenticationException("You do not have access to this chat.");
    }
    chatService.endChat(conversationUuid);

    nodeInformationStore.clearNodeInformationForUser();
    return ResponseEntity.ok().build();
  }

  @SneakyThrows
  @GetMapping("/{conversationId}")
  @PreAuthorize("@permissionEvaluator.hasAnyRole('CHAT')")
  public ResponseEntity<ChatDTO> getChatHistory(@PathVariable String conversationId) {
    UUID conversationUuid;
    try {
      conversationUuid = UUID.fromString(conversationId);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
    if (!chatService.isOwner(conversationUuid)) {
      throw new AuthenticationException("You do not have access to this chat.");
    }
    ChatDTO history = chatService.getChatDto(conversationUuid);
    return ResponseEntity.ok(history);
  }

  @GetMapping("/all")
  @PreAuthorize("@permissionEvaluator.hasAnyRole('CHAT')")
  public ResponseEntity<List<ChatInfoDTO>> getAllChats() {
    List<ChatInfoDTO> chats = chatService.getAllUserChats();
    return ResponseEntity.ok(chats);
  }
}
