package com.travelaide.langchain.agents.activities.classification;

import com.travelaide.langchain.agents.activities.storage.ActivityAgentStore;
import com.travelaide.langchain.agents.activities.storage.ActivityAgentStoreTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import dev.langchain4j.model.chat.ChatModel;

public class ActivityClassifierAgent extends AbstractFormattedAgent<ActivitiesSpecification> {

  private static final String SYSTEM_MESSAGE =
      """
    You are an expert specialist in classifying tourist attractions.

    TASK:
    Based on the user's preferences and the list of existing attraction type names provided in the context:
    - Extract the most important attraction types for the user
    - For each attraction type, identify the BROAD, GENERAL CATEGORY rather than specific subtypes
    - Always prefer general, reusable categories over narrow, specific ones
    - Use existing names from the provided list if there's a general category match
    - If no matching general category exists, create a new broad category name
    - Store only ONE attraction type per entry
    - Do NOT include attraction types the user explicitly doesn't want

    CATEGORY GENERALIZATION RULES:
    - Identify the broader category that encompasses the user's specific interest
    - Avoid creating overly specific categories based on particular themes, time periods, subjects, or subtypes
    - Focus on the general type of place or activity rather than its specific content, theme, or focus
    - Think in terms of reusable, universal categories that could apply to many similar attractions

    OUTPUT: Return a valid JSON object matching the AttractionsSpecification format.
    """;

  public ActivityClassifierAgent(ChatModel chatModel, ActivityAgentStore activityAgentStore) {
    super(SYSTEM_MESSAGE, chatModel);
    registerPreRequestTools(new ActivityAgentStoreTool(activityAgentStore));
  }
}
