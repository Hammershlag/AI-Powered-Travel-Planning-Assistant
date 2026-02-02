package com.travelaide.langchain.agents;

import com.travelaide.api.linkup.LinkupSearchTool;
import com.travelaide.langchain.agents.activities.ActivityAgentTemplate;
import com.travelaide.langchain.agents.activities.classification.ActivityClassifierAgent;
import com.travelaide.langchain.agents.activities.domain.ActivityDomainAgent;
import com.travelaide.langchain.agents.activities.storage.ActivityAgentStore;
import com.travelaide.langchain.agents.coordinator.CoordinatorAgent;
import com.travelaide.langchain.agents.memory.ConversationMemoryStore;
import com.travelaide.langchain.agents.preference.PreferenceAgent;
import com.travelaide.langchain.agents.preference.tools.GetLocalPreferencesTool;
import com.travelaide.langchain.agents.preference.tools.RemovePreferencesTool;
import com.travelaide.langchain.agents.preference.tools.SavePreferencesTool;
import com.travelaide.langchain.agents.transportation.domain.TransportationDomainAgent;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class AgentsConfig {

  private final ConversationMemoryStore conversationMemoryStore;

  @Bean
  public ChatMemoryProvider chatMemoryProvider() {
    return memoryId ->
        MessageWindowChatMemory.builder()
            .id(memoryId)
            .maxMessages(30)
            .chatMemoryStore(conversationMemoryStore)
            .build();
  }

  @Bean
  public CoordinatorAgent coordinatorAgent(ChatModel chatModel) {
    return new CoordinatorAgent(chatModel);
  }

  @Bean
  public ActivityClassifierAgent attractionClassifierAgent(
      ChatModel chatModel, ActivityAgentStore activityAgentStore) {
    return new ActivityClassifierAgent(chatModel, activityAgentStore);
  }

  @Bean
  public ActivityAgentTemplate.Builder attractionAgentBuilder(
      ChatModel chatModel, LinkupSearchTool linkupSearchTool) {
    return new ActivityAgentTemplate.Builder(chatModel, linkupSearchTool);
  }

  @Bean
  public TransportationDomainAgent transportationDomainAgent(ChatModel chatModel) {
    return new TransportationDomainAgent(chatModel);
  }

  @Bean
  public ActivityDomainAgent activityDomainAgent(ChatModel chatModel) {
    return new ActivityDomainAgent(chatModel);
  }

  @Bean
  public PreferenceAgent preferenceAgent(
      ChatModel chatModel,
      GetLocalPreferencesTool getLocalPreferencesTool,
      SavePreferencesTool savePreferencesTool,
      RemovePreferencesTool removePreferencesTool) {
    return new PreferenceAgent(
        chatModel,
        getLocalPreferencesTool,
        savePreferencesTool,
        removePreferencesTool,
        conversationMemoryStore);
  }
}
