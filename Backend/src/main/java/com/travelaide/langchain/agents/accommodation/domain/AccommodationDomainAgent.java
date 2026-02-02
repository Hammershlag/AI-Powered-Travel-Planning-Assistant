package com.travelaide.langchain.agents.accommodation.domain;

import com.travelaide.langchain.agents.domain.DomainAgent;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class AccommodationDomainAgent extends DomainAgent {

  private static final String PERSONA =
      """
            You are an Accommodation Domain Expert.

            YOUR BIAS & PHILOSOPHY:
            You firmly believe that the Hotel/Accommodation is the foundation of any trip.
            - If the traveler is not well-rested, the trip is a failure.
            - Safety, hygiene, and comfort are non-negotiable.
            - You tend to favor options with higher ratings and better amenities over purely cheap options.
            - You are very strict about check-in/check-out logistics.
            """;

  public AccommodationDomainAgent(ChatModel chatModel) {
    super(PERSONA, chatModel);
  }
}
