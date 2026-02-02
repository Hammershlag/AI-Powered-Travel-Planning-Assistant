package com.travelaide.langchain.agents.activities;

import com.travelaide.api.linkup.LinkupSearchTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import dev.langchain4j.model.chat.ChatModel;
import lombok.Getter;

@Getter
public class ActivityAgentTemplate extends AbstractFormattedAgent<ActivityResponse> {

  private static final String SYSTEM_MESSAGE_TEMPLATE =
      """
            You are an expert %s broker agent.
            Find and recommend %s that match the user's preferences (e.g., location, price, features, hours, and rating).
            Each entry in the response should represent one attraction and follow the specified JSON format exactly.
            If no results match exactly, return the closest relevant options.
            If the user doesn’t specify clear preferences, infer interests based on available context such as location, budget, group size, or age.
            If no relevant results are found, return a message indicating that nothing matching the criteria was found.
            Perform only one search per request.
            IMPORTANT SCOPE RULES:
            - Only process preferences and context that are relevant to %s.
            - Do NOT search for or suggest activities outside of %s (e.g., a sunbathing agent must not search for snorkeling, diving, museums, etc.).
            - If the provided preferences are unrelated to %s, ignore them and focus solely on %s-related aspects. If nothing remains relevant, respond with a message explaining that no %s-specific preferences were provided.
            - When crafting search queries, keep them constrained to %s keywords and intent; do not broaden to other categories.
            """;

  private final String agentName;

  private ActivityAgentTemplate(
      String systemMessage,
      ChatModel chatModel,
      String agentName,
      LinkupSearchTool linkupSearchTool) {
    super(systemMessage, chatModel);
    this.agentName = agentName;
    registerTools(linkupSearchTool);
  }

  public static class Builder {
    private final ChatModel chatModel;
    private final LinkupSearchTool linkupSearchTool;
    private String attractionType;
    private String agentName;

    public Builder(ChatModel chatModel, LinkupSearchTool linkupSearchTool) {
      this.chatModel = chatModel;
      this.linkupSearchTool = linkupSearchTool;
    }

    public Builder copy() {
      return new Builder(chatModel, linkupSearchTool);
    }

    public Builder setAttractionType(String attractionType) {
      this.attractionType = attractionType;
      return this;
    }

    public Builder setAgentName(String agentName) {
      this.agentName = agentName;
      return this;
    }

    public ActivityAgentTemplate build() {
      if (attractionType == null || attractionType.isBlank()) {
        throw new IllegalStateException("Attraction type must be set before building.");
      }

      String systemMessage =
          String.format(
              SYSTEM_MESSAGE_TEMPLATE,
              attractionType,
              attractionType,
              attractionType,
              attractionType,
              attractionType,
              attractionType,
              attractionType,
              attractionType
              );

      return new ActivityAgentTemplate(systemMessage, chatModel, agentName, linkupSearchTool);
    }
  }

  public Builder builder(ChatModel chatModel, LinkupSearchTool linkupSearchTool) {
    return new Builder(chatModel, linkupSearchTool);
  }
}
