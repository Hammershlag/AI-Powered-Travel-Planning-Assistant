package com.travelaide.chat.history;

import com.travelaide.langchain.agents.assistant.AssistantService;
import com.travelaide.langchain.graphs.main.AssistantNode;
import com.travelaide.node.state.NodeInformationStore;
import com.travelaide.node.state.NodeState;
import com.travelaide.user.UserData;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatInitializationService {

  private final AssistantService assistantService;
  private final ChatService chatService;
  private final NodeInformationStore nodeInformationStore;

  @Async
  public void generateWelcomeMessage(UUID chatId, UserData user) {
    log.info("Starting background generation for chat {}", chatId);
    nodeInformationStore.updateNodeInformation(AssistantNode.NODE_ID, NodeState.RUNNING);

    try {
      String initialPrompt =
          """
                Context: You are initiating a new chat with a returning user.
                User Name: %s
                Language: %s

                Instructions:
                1. Greet the user warmly in their language.
                2. If they have past preferences, pick ONLY ONE single strongest interest. Mention it as a playful suggestion or starter.
                3. CRITICAL: Ensure your offer to help is BROAD. Do NOT suggest you can only help if they choose that specific interest. Use phrasing like "I'd love to help with that OR any other adventure you have in mind."
                4. NEGATIVE CONSTRAINT: Do NOT list their preferences. Do NOT summarize their profile.
                5. NEGATIVE CONSTRAINT: Do NOT mention specific dates, years, or durations from their history.
                6. Keep the message brief and friendly.
                """
              .formatted(user.getFirstName(), user.getLanguage());

      var initialResponse = assistantService.chat(chatId.toString(), initialPrompt);

      // Save the result back to the chat service
      chatService.addMessage(chatId, MessageType.ASSISTANT, initialResponse.getResponse());
      nodeInformationStore.updateNodeInformation(AssistantNode.NODE_ID, NodeState.COMPLETED);
      log.info("Initial message generated and saved for chat {}", chatId);
    } catch (Exception e) {
      log.error("Failed to generate initial message for chat {}", chatId, e);
    }
  }
}
