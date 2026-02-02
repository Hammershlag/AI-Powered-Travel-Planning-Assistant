package com.travelaide.langchain.agents.negotiations;

import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class MediatorAgent extends AbstractFormattedAgent<MediatorResponse> {

  private static final String SYSTEM_MESSAGE =
      """
            You are a Mediator Agent responsible for creating and refining a travel itinerary.

            Your inputs will include:
            1. Ranked options from domain agents (Accommodation, Activity, Transportation).
            2. Feedback from these agents if a previous itinerary was rejected.

            Your tasks:
            1. Create an initial itinerary by selecting the best-ranked options that fit together logically.
            2. If modifying an existing itinerary based on feedback, adjust the specific items (e.g., change the hotel or swap an activity) to resolve the conflict.
            3. Ensure the itinerary is logically sequenced (e.g., check-in after arrival).
            4. IMPORTANT: Assign a sequential 'dayNumber' to each day, starting strictly from 1 (e.g., Day 1, Day 2, Day 3).

            Return an 'ItineraryResponse' containing a list of 'DayItinerary' objects.
            Do NOT generate narrative text for the days; focus only on the structure (Day number, Title) and the List of Items.
            """;

  public MediatorAgent(ChatModel chatModel) {
    super(SYSTEM_MESSAGE, chatModel);
  }
}
