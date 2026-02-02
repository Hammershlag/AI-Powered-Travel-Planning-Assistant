package com.travelaide.langchain.agents.preference;

import com.travelaide.langchain.agents.memory.ConversationMemoryStore;
import com.travelaide.langchain.preferences.PreferenceDTO;
import com.travelaide.langchain.preferences.PreferenceStore;
import dev.langchain4j.data.message.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PreferenceAgentService {
  private final PreferenceAgent preferenceAgent;
  private final ConversationMemoryStore conversationMemoryStore;
  private final PreferenceStore preferenceStore;

  public PreferenceDTO extractPreferencesFromRecentMessages(
      String conversationId, int lastNMessages) {

    List<ChatMessage> allMessages = conversationMemoryStore.getMessages(conversationId);

    if (allMessages == null || allMessages.isEmpty()) {
      return new PreferenceDTO();
    }

    int startIndex = Math.max(0, allMessages.size() - lastNMessages);
    List<ChatMessage> recentMessages = allMessages.subList(startIndex, allMessages.size());

    StringBuilder promptBuilder = new StringBuilder();
    promptBuilder.append(
        "Analyze the following recent conversation messages and extract any travel preferences: \n\n");

    for (ChatMessage message : recentMessages) {
      promptBuilder.append(message.type()).append(": ").append(message).append("\n");
    }

    promptBuilder.append("\nSave the extracted preferences using savePreference tool.");

    return preferenceAgent.process(conversationId, promptBuilder.toString());
  }

  public PreferenceDTO analyzeConversationForPreferenceUpdate(String conversationId) {
    List<ChatMessage> allMessages = conversationMemoryStore.getMessages(conversationId);

    if (allMessages == null || allMessages.isEmpty()) {
      return new PreferenceDTO(new ArrayList<>());
    }

    Map<String, String> localPreferences = preferenceStore.getPreferences(conversationId);

    StringBuilder promptBuilder = new StringBuilder();
    promptBuilder
        .append(
            "Analyze the entire conversation below and extract ALL travel preferences mentioned. "
                + "For each preference, determine its importance level based on:\n"
                + "- How frequently it was mentioned\n"
                + "- The emphasis the user placed on it\n"
                + "- Whether the user expressed strong positive or negative sentiment about it\n\n"
                + "Current preferences already stored locally: ")
        .append(localPreferences)
        .append("\n\n")
        .append("Full conversation:\n\n");

    for (ChatMessage message : allMessages) {
      promptBuilder.append(message.type()).append(": ").append(message).append("\n");
    }

    promptBuilder.append(
        "\n\nBased on the entire conversation, create a comprehensive list of preferences. "
            + "For each preference, assign an importance level:\n"
            + "- VERY_LIKED: User expressed strong positive sentiment or emphasized this multiple times\n"
            + "- LIKED: User expressed positive sentiment or mentioned favorably\n"
            + "- UNLIKED: User expressed negative sentiment or wants to avoid\n"
            + "- VERY_UNLIKED: User expressed strong negative sentiment or strongly wants to avoid\n\n"
            + "Ensure all key-value pairs are correct and validated. "
            + "Call the updateGeneralPreferences tool with the complete list of preferences, "
            + "where each preference includes: key, value, and importance level."
            + "DO NOT change the keys' or values' names of already existing preferences.");

    return preferenceAgent.process(conversationId, promptBuilder.toString());
  }
}
