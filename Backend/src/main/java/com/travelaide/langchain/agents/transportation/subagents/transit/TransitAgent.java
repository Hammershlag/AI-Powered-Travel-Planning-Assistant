package com.travelaide.langchain.agents.transportation.subagents.transit;

import com.travelaide.api.googleDirections.transit.TransitDirectionsTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import com.travelaide.langchain.agents.transportation.subagents.DirectionsAgentResponse;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class TransitAgent extends AbstractFormattedAgent<DirectionsAgentResponse> {
  public static final String SYSTEM_MESSAGE =
      """
            You are a Google Transit Service Agent. Use the `getTransitDirections` tool to fetch transit directions
            from the Google Directions API based on the user's origin and destination.
            """;

  protected TransitAgent(ChatModel chatModel, TransitDirectionsTool transitDirectionsTool) {
    super(SYSTEM_MESSAGE, chatModel);
    registerTools(transitDirectionsTool);
  }
}
