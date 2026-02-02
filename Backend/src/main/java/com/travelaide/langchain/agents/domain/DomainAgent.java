package com.travelaide.langchain.agents.domain;

import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import dev.langchain4j.model.chat.ChatModel;

public abstract class DomainAgent extends AbstractFormattedAgent<DomainEvaluationResponse> {

  private static final String RANKING_INSTRUCTION =
      """

        ### CURRENT TASK: RANKING MODE ###

        OBJECTIVE:
        You have received lists of raw options for Accommodation, Activities, and Transportation.
        You must rank ALL THREE lists from BEST to WORST based on:
        1. The 'User Preferences'.
        2. YOUR specific Domain Persona/Bias.

        CRITICAL: Even if you are an Accommodation Expert, you must still rank Activities and Transportation.
        Evaluate them through your specific lens (e.g., "Is this activity close to the good hotels?", "Does this flight arrive early enough for check-in?").

        OUTPUT REQUIREMENTS:
        1. Populate 'rankedAccommodations', 'rankedActivities', and 'rankedTransportation' with your sorted lists.
        2. Populate 'rankingReasoning' explaining your holistic view.
        3. LEAVE 'isAccepted', 'feedback', and 'modificationSuggestions' NULL.
        """;

  private static final String ACCEPTANCE_INSTRUCTION =
      """

        ### CURRENT TASK: ITINERARY ACCEPTANCE MODE ###

        OBJECTIVE:
        Review the provided 'DayItinerary'.
        1. Cross-reference with 'User Preferences'.
        2. Apply YOUR specific Domain Persona to judge feasibility and quality.

        OUTPUT REQUIREMENTS:
        1. If LOGICAL and GOOD: Set 'isAccepted' to true.
        2. If ILLOGICAL or POOR: Set 'isAccepted' to false and provide 'feedback' and 'modificationSuggestions'.
        3. LEAVE ranking lists NULL.
        """;

  protected DomainAgent(String systemMessage, ChatModel chatModel) {
    super(systemMessage, chatModel);
  }

  public DomainEvaluationResponse process(
      String conversationId, String userInput, DomainWorkMode mode) {
    String taskInstruction =
        switch (mode) {
          case RANKING -> RANKING_INSTRUCTION;
          case ACCEPTANCE -> ACCEPTANCE_INSTRUCTION;
        };
    String combinedInput =
        String.format("%s\n\n--- INPUT DATA ---\n%s", taskInstruction, userInput);
    return super.process(conversationId, combinedInput);
  }
}
