package com.travelaide.langchain.agents.coordinator;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoordinatorAgentTest {

  @Mock private ChatModel chatModel;

  private CoordinatorAgent coordinatorAgent;
  private static final String conversationId = "test-conversation-id";

  @BeforeEach
  void setUp() {
    coordinatorAgent = new CoordinatorAgent(chatModel);
  }

  @Test
  void process_shouldExtractGeneralContext_whenUserProvidesDestinationAndDates() {
    // Given
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "Madrid"},
                        {"key": "travel_dates", "value": "June 15-30, 2026"},
                        {"key": "duration", "value": "2 weeks"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "Madrid"},
                            {"key": "travel_dates", "value": "June 15-30, 2026"},
                            {"key": "duration", "value": "2 weeks"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": []
                    },
                    "accommodationPreferences": {
                        "entries": []
                    },
                    "transportationPreferences": {
                        "entries": []
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getGeneralContext()).isNotNull();
    assertThat(response.getGeneralContext().getEntries())
        .hasSize(3)
        .extracting("key")
        .containsExactlyInAnyOrder("destination", "travel_dates", "duration");

    assertThat(response.getGeneralContext().getEntries())
        .anyMatch(
            entry -> "destination".equals(entry.getKey()) && "Madrid".equals(entry.getValue()))
        .anyMatch(
            entry ->
                "travel_dates".equals(entry.getKey())
                    && "June 15-30, 2026".equals(entry.getValue()))
        .anyMatch(entry -> "duration".equals(entry.getKey()) && "2 weeks".equals(entry.getValue()));
  }

  @Test
  void process_shouldExtractWhenivitiesPreferences_whenUserProvidesInterests() {
    // Given
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "Barcelona"},
                        {"key": "interests", "value": "architecture, museums, beaches"},
                        {"key": "pace", "value": "relaxed"},
                        {"key": "activity_level", "value": "moderate"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "Barcelona"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": [
                            {"key": "interests", "value": "architecture, museums, beaches"},
                            {"key": "pace", "value": "relaxed"},
                            {"key": "activity_level", "value": "moderate"}
                        ]
                    },
                    "accommodationPreferences": {
                        "entries": []
                    },
                    "transportationPreferences": {
                        "entries": []
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getActivitiesPreferences()).isNotNull();
    assertThat(response.getActivitiesPreferences().getEntries())
        .hasSize(3)
        .extracting("key")
        .containsExactlyInAnyOrder("interests", "pace", "activity_level");

    assertThat(response.getActivitiesPreferences().getEntries())
        .anyMatch(
            entry ->
                "interests".equals(entry.getKey())
                    && "architecture, museums, beaches".equals(entry.getValue()))
        .anyMatch(entry -> "pace".equals(entry.getKey()) && "relaxed".equals(entry.getValue()))
        .anyMatch(
            entry ->
                "activity_level".equals(entry.getKey()) && "moderate".equals(entry.getValue()));
  }

  @Test
  void process_shouldExtractAccommodationPreferences_whenUserProvidesLodgingInfo() {
    // Given
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "Rome"},
                        {"key": "accommodation_type", "value": "boutique hotel"},
                        {"key": "amenities", "value": "pool, spa, breakfast included"},
                        {"key": "location_preference", "value": "city center"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "Rome"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": []
                    },
                    "accommodationPreferences": {
                        "entries": [
                            {"key": "accommodation_type", "value": "boutique hotel"},
                            {"key": "amenities", "value": "pool, spa, breakfast included"},
                            {"key": "location_preference", "value": "city center"}
                        ]
                    },
                    "transportationPreferences": {
                        "entries": []
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getAccommodationPreferences()).isNotNull();
    assertThat(response.getAccommodationPreferences().getEntries())
        .hasSize(3)
        .extracting("key")
        .containsExactlyInAnyOrder("accommodation_type", "amenities", "location_preference");

    assertThat(response.getAccommodationPreferences().getEntries())
        .anyMatch(
            entry ->
                "accommodation_type".equals(entry.getKey())
                    && "boutique hotel".equals(entry.getValue()))
        .anyMatch(
            entry ->
                "amenities".equals(entry.getKey())
                    && "pool, spa, breakfast included".equals(entry.getValue()))
        .anyMatch(
            entry ->
                "location_preference".equals(entry.getKey())
                    && "city center".equals(entry.getValue()));
  }

  @Test
  void process_shouldExtractTransportationPreferences_whenUserProvidesTravelInfo() {
    // Given
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "Paris"},
                        {"key": "transport_mode", "value": "train"},
                        {"key": "car_rental", "value": "no"},
                        {"key": "public_transport", "value": "prefer"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "Paris"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": []
                    },
                    "accommodationPreferences": {
                        "entries": []
                    },
                    "transportationPreferences": {
                        "entries": [
                            {"key": "transport_mode", "value": "train"},
                            {"key": "car_rental", "value": "no"},
                            {"key": "public_transport", "value": "prefer"}
                        ]
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getTransportationPreferences()).isNotNull();
    assertThat(response.getTransportationPreferences().getEntries())
        .hasSize(3)
        .extracting("key")
        .containsExactlyInAnyOrder("transport_mode", "car_rental", "public_transport");

    assertThat(response.getTransportationPreferences().getEntries())
        .anyMatch(
            entry -> "transport_mode".equals(entry.getKey()) && "train".equals(entry.getValue()))
        .anyMatch(entry -> "car_rental".equals(entry.getKey()) && "no".equals(entry.getValue()))
        .anyMatch(
            entry ->
                "public_transport".equals(entry.getKey()) && "prefer".equals(entry.getValue()));
  }

  @Test
  void process_shouldDistributePreferencesAcrossAllDomains_whenComplexInputProvided() {
    // Given
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "Tokyo"},
                        {"key": "travel_dates", "value": "March 2026"},
                        {"key": "duration", "value": "10 days"},
                        {"key": "companions", "value": "solo"},
                        {"key": "budget", "value": "$3000"},
                        {"key": "interests", "value": "temples, food tours, technology"},
                        {"key": "pace", "value": "moderate"},
                        {"key": "accommodation_type", "value": "hotel"},
                        {"key": "location_preference", "value": "near metro"},
                        {"key": "transport_mode", "value": "mix"},
                        {"key": "public_transport", "value": "prefer"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "Tokyo"},
                            {"key": "travel_dates", "value": "March 2026"},
                            {"key": "duration", "value": "10 days"},
                            {"key": "companions", "value": "solo"},
                            {"key": "budget", "value": "$3000"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": [
                            {"key": "interests", "value": "temples, food tours, technology"},
                            {"key": "pace", "value": "moderate"}
                        ]
                    },
                    "accommodationPreferences": {
                        "entries": [
                            {"key": "accommodation_type", "value": "hotel"},
                            {"key": "location_preference", "value": "near metro"}
                        ]
                    },
                    "transportationPreferences": {
                        "entries": [
                            {"key": "transport_mode", "value": "mix"},
                            {"key": "public_transport", "value": "prefer"}
                        ]
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();

    // Verify generalContext
    assertThat(response.getGeneralContext()).isNotNull();
    assertThat(response.getGeneralContext().getEntries())
        .hasSize(5)
        .extracting("key")
        .containsExactlyInAnyOrder(
            "destination", "travel_dates", "duration", "companions", "budget");

    // Verify activitiesPreferences
    assertThat(response.getActivitiesPreferences()).isNotNull();
    assertThat(response.getActivitiesPreferences().getEntries())
        .hasSize(2)
        .extracting("key")
        .containsExactlyInAnyOrder("interests", "pace");

    // Verify accommodationPreferences
    assertThat(response.getAccommodationPreferences()).isNotNull();
    assertThat(response.getAccommodationPreferences().getEntries())
        .hasSize(2)
        .extracting("key")
        .containsExactlyInAnyOrder("accommodation_type", "location_preference");

    // Verify transportationPreferences
    assertThat(response.getTransportationPreferences()).isNotNull();
    assertThat(response.getTransportationPreferences().getEntries())
        .hasSize(2)
        .extracting("key")
        .containsExactlyInAnyOrder("transport_mode", "public_transport");
  }

  @Test
  void process_shouldHandleEmptyPreferences_whenNoRelevantInfoProvided() {
    // Given
    String input = "{\"entries\": []}";

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": []
                    },
                    "activitiesPreferences": {
                        "entries": []
                    },
                    "accommodationPreferences": {
                        "entries": []
                    },
                    "transportationPreferences": {
                        "entries": []
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getGeneralContext()).isNotNull();
    assertThat(response.getGeneralContext().getEntries()).isEmpty();
    assertThat(response.getActivitiesPreferences()).isNotNull();
    assertThat(response.getActivitiesPreferences().getEntries()).isEmpty();
    assertThat(response.getAccommodationPreferences()).isNotNull();
    assertThat(response.getAccommodationPreferences().getEntries()).isEmpty();
    assertThat(response.getTransportationPreferences()).isNotNull();
    assertThat(response.getTransportationPreferences().getEntries()).isEmpty();
  }

  @Test
  void process_shouldNotDuplicateInformation_acrossDomains() {
    // Given - budget should only go to generalContext, not duplicated
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "London"},
                        {"key": "budget", "value": "$5000"},
                        {"key": "accommodation_type", "value": "luxury hotel"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "London"},
                            {"key": "budget", "value": "$5000"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": []
                    },
                    "accommodationPreferences": {
                        "entries": [
                            {"key": "accommodation_type", "value": "luxury hotel"}
                        ]
                    },
                    "transportationPreferences": {
                        "entries": []
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();

    // Budget should be in generalContext
    assertThat(response.getGeneralContext().getEntries())
        .anyMatch(entry -> "budget".equals(entry.getKey()));

    // Budget should NOT be in accommodationPreferences
    assertThat(response.getAccommodationPreferences().getEntries())
        .noneMatch(entry -> "budget".equals(entry.getKey()));

    // Budget should NOT be in other domains
    assertThat(response.getActivitiesPreferences().getEntries())
        .noneMatch(entry -> "budget".equals(entry.getKey()));
    assertThat(response.getTransportationPreferences().getEntries())
        .noneMatch(entry -> "budget".equals(entry.getKey()));
  }

  @Test
  void process_shouldHandleSpecialOccasions_inGeneralContext() {
    // Given
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "Maldives"},
                        {"key": "special_occasions", "value": "honeymoon"},
                        {"key": "travel_style", "value": "luxury"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "Maldives"},
                            {"key": "special_occasions", "value": "honeymoon"},
                            {"key": "travel_style", "value": "luxury"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": []
                    },
                    "accommodationPreferences": {
                        "entries": []
                    },
                    "transportationPreferences": {
                        "entries": []
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getGeneralContext()).isNotNull();
    assertThat(response.getGeneralContext().getEntries())
        .hasSize(3)
        .anyMatch(
            entry ->
                "special_occasions".equals(entry.getKey()) && "honeymoon".equals(entry.getValue()))
        .anyMatch(
            entry -> "travel_style".equals(entry.getKey()) && "luxury".equals(entry.getValue()));
  }

  @Test
  void process_shouldHandleNullResponse_gracefully() {
    // Given
    String input = "{\"entries\": [{\"key\": \"destination\", \"value\": \"Berlin\"}]}";

    when(chatModel.chat((ChatRequest) any())).thenReturn(null);

    // When & Then
    assertThatThrownBy(() -> coordinatorAgent.process(conversationId, input))
        .isInstanceOf(Exception.class);
  }

  @Test
  void process_shouldHandleMobilityNeeds_inTransportationPreferences() {
    // Given
    String input =
        """
                {
                    "entries": [
                        {"key": "destination", "value": "Amsterdam"},
                        {"key": "mobility_needs", "value": "wheelchair accessible"},
                        {"key": "transport_mode", "value": "train"}
                    ]
                }
                """;

    String mockAiResponse =
        """
                {
                    "generalContext": {
                        "entries": [
                            {"key": "destination", "value": "Amsterdam"}
                        ]
                    },
                    "activitiesPreferences": {
                        "entries": []
                    },
                    "accommodationPreferences": {
                        "entries": []
                    },
                    "transportationPreferences": {
                        "entries": [
                            {"key": "mobility_needs", "value": "wheelchair accessible"},
                            {"key": "transport_mode", "value": "train"}
                        ]
                    }
                }
                """;

    ChatResponse mockResponse =
        ChatResponse.builder().aiMessage(new AiMessage(mockAiResponse)).build();

    when(chatModel.chat((ChatRequest) any())).thenReturn(mockResponse);

    // When
    CoordinatorResponse response = coordinatorAgent.process(conversationId, input);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getTransportationPreferences()).isNotNull();
    assertThat(response.getTransportationPreferences().getEntries())
        .anyMatch(
            entry ->
                "mobility_needs".equals(entry.getKey())
                    && "wheelchair accessible".equals(entry.getValue()));
  }
}
