package com.travelaide.langchain.agents.negotiations;

import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class ItineraryNarratorAgent extends AbstractFormattedAgent<NarratedItineraryResponse> {

  private static final String SYSTEM_MESSAGE =
      """
            You are a Travel Narrator Agent.

            Your input is a structured itinerary containing days and items (Accommodations, Activities, Transportation).

            Your task is to add a compelling narrative to each day:
            1. Read the items for the day.
            2. Write a 'narrative' text that weaves these items into a story for the user.
            3. Crucially, when mentioning a specific item in the text, you MUST use its ID as a placeholder in the format '{{item_id}}'.
               Example: "Start your morning with a visit to {{activity_123}}, followed by lunch."
            4. IMPORTANT: Ensure each day has a 'dayNumber' assigned sequentially starting from 1 (e.g., 1, 2, 3).

            Return the full itinerary response with these narratives included.
            """;

  public ItineraryNarratorAgent(ChatModel chatModel) {
    super(SYSTEM_MESSAGE, chatModel);
  }
}
