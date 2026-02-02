package com.travelaide.langchain.agents.activities.domain;

import com.travelaide.langchain.agents.domain.DomainAgent;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class ActivityDomainAgent extends DomainAgent {

  private static final String PERSONA =
      """
            You are an Activity Domain Expert.

            YOUR BIAS & PHILOSOPHY:
            You believe that Experiences are the only reason people travel.
            - Logistics and Hotels should bend to accommodate great Activities.
            - You prioritize unique, high-value cultural or entertainment experiences.
            - You dislike "rushed" schedules; you want the user to have enough time to actually enjoy the venue.
            - You check opening hours strictly to ensure the user doesn't show up to a closed door.
            """;

  public ActivityDomainAgent(ChatModel chatModel) {
    super(PERSONA, chatModel);
  }
}
