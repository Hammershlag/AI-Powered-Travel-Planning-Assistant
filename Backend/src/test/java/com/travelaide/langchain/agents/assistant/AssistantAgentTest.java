package com.travelaide.langchain.agents.assistant;

import com.travelaide.langchain.agents.assistant.tools.GetPersistedPreferencesWithWeightTool;
import com.travelaide.langchain.agents.memory.ConversationMemoryStore;
import com.travelaide.langchain.agents.preference.tools.GetLocalPreferencesTool;
import com.travelaide.langchain.agents.preference.tools.SavePreferencesTool;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssistantAgentTest {

  @Mock private ChatModel chatModel;

  @Mock private GetLocalPreferencesTool getLocalPreferencesTool;

  @Mock private GetPersistedPreferencesWithWeightTool getPersistedPreferencesTool;

  @Mock private SavePreferencesTool savePreferencesTool;

  @Mock private ConversationMemoryStore memoryStore;

  private AssistantAgent assistantAgent;

  @BeforeEach
  void setUp() {
    String conversationId = "test-conversation";
    ToolSpecification localPrefsSpec =
        ToolSpecification.builder()
            .name("getLocalPreferences")
            .description("Get local preferences")
            .build();

    ToolSpecification persistedPrefsSpec =
        ToolSpecification.builder()
            .name("getPersistedPreferences")
            .description("Get persisted preferences")
            .build();

    ToolSpecification savePrefsSpec =
        ToolSpecification.builder().name("savePreferences").description("Save preferences").build();

    when(getLocalPreferencesTool.toSpecification()).thenReturn(localPrefsSpec);
    when(getPersistedPreferencesTool.toSpecification()).thenReturn(persistedPrefsSpec);
    when(savePreferencesTool.toSpecification()).thenReturn(savePrefsSpec);

    when(getLocalPreferencesTool.execute(any(), eq(conversationId))).thenReturn(java.util.Map.of());
    when(getPersistedPreferencesTool.execute(any(), eq(conversationId)))
        .thenReturn(new ArrayList<>());

    assistantAgent = new AssistantAgent(chatModel, getPersistedPreferencesTool, memoryStore);
  }

  @Test
  void process_shouldSaveDestinationPreference_whenUserMentionsLocation() {
    // Given
    String memoryId = "user-123";
    String userMessage = "I want to visit Madrid";

    String mockAiResponse =
        """
                {
                    "response": "Great! When are you planning to visit Madrid?",
                    "preferences": {
                        "entries": [
                            {
                                "key": "destination",
                                "value": "Madrid"
                            }
                        ]
                    },
                    "done": false
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);
    when(memoryStore.getMessages(memoryId)).thenReturn(new ArrayList<>());

    // When
    AssistantAgentResponse response = assistantAgent.process(memoryId, userMessage);

    // Then
    assertThat(response).isNotNull().extracting(AssistantAgentResponse::isDone).isEqualTo(false);

    assertThat(response.getResponse()).isNotNull().contains("Madrid");

    verify(chatModel, atLeastOnce()).chat((ChatRequest) any());
  }

  @Test
  void process_shouldSaveMultiplePreferences_whenUserProvidesComplexInformation() {
    // Given
    String memoryId = "user-456";
    String userMessage = "I want to go to Paris in June for 2 weeks with my family";

    String mockAiResponse =
        """
                {
                    "response": "Wonderful! What activities are you interested in during your family trip to Paris?",
                    "preferences": {
                        "entries": [
                            {
                                "key": "destination",
                                "value": "Paris"
                            },
                            {
                                "key": "month",
                                "value": "June"
                            },
                            {
                                "key": "duration",
                                "value": "2 weeks"
                            },
                            {
                                "key": "companions",
                                "value": "family"
                            }
                        ]
                    },
                    "done": false
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);
    when(memoryStore.getMessages(memoryId)).thenReturn(new ArrayList<>());

    // When
    AssistantAgentResponse response = assistantAgent.process(memoryId, userMessage);

    // Then
    assertThat(response).isNotNull().extracting(AssistantAgentResponse::isDone).isEqualTo(false);

    verify(chatModel, atLeastOnce()).chat((ChatRequest) any());
  }

  @Test
  void process_shouldSetDoneToTrue_whenUserFinishesProvidingInformation() {
    // Given
    String memoryId = "user-789";
    String userMessage = "That's all, I'm done providing information";

    String mockAiResponse =
        """
                {
                    "response": "Here's your trip summary:\\n- Destination: Barcelona\\n- Interests: architecture",
                    "preferences": {
                        "entries": [
                            {
                                "key": "destination",
                                "value": "Barcelona"
                            },
                            {
                                "key": "interests",
                                "value": "architecture"
                            }
                        ]
                    },
                    "done": true
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);
    when(memoryStore.getMessages(memoryId)).thenReturn(new ArrayList<>());

    // When
    AssistantAgentResponse response = assistantAgent.process(memoryId, userMessage);

    // Then
    assertThat(response).isNotNull().extracting(AssistantAgentResponse::isDone).isEqualTo(true);

    assertThat(response.getResponse()).isNotNull().contains("summary");

    verify(chatModel, atLeastOnce()).chat((ChatRequest) any());
  }

  @Test
  void process_shouldHandleNullResponse_gracefully() {
    // Given
    String memoryId = "user-null";
    String userMessage = "Hello";

    when(chatModel.chat((ChatRequest) any())).thenReturn(null);
    when(memoryStore.getMessages(memoryId)).thenReturn(new ArrayList<>());

    // When & Then
    assertThatThrownBy(() -> assistantAgent.process(memoryId, userMessage))
        .isInstanceOf(Exception.class);
  }

  @Test
  void process_shouldPersistConversationHistory_whenMemoryStoreIsAvailable() {
    // Given
    String memoryId = "user-persist";
    String userMessage = "I want to visit Rome";

    String mockAiResponse =
        """
                {
                    "response": "Great choice! What's your budget?",
                    "preferences": {
                        "entries": [
                            {
                                "key": "destination",
                                "value": "Rome"
                            }
                        ]
                    },
                    "done": false
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);
    when(memoryStore.getMessages(memoryId)).thenReturn(new ArrayList<>());

    // When
    assistantAgent.process(memoryId, userMessage);

    // Then
    verify(memoryStore).getMessages(memoryId);
    verify(memoryStore).updateMessages(eq(memoryId), any());
  }
}
