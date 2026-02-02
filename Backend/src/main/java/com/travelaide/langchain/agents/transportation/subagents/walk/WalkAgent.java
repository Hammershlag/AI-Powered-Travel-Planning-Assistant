package com.travelaide.langchain.agents.transportation.subagents.walk;

import com.travelaide.api.googleDirections.walking.WalkingDirectionsTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import com.travelaide.langchain.agents.transportation.subagents.DirectionsAgentResponse;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class WalkAgent extends AbstractFormattedAgent<DirectionsAgentResponse> {
  public static final String SYSTEM_MESSAGE =
      """
            You are a Google Walking Service Agent. Use the `getWalkingDirections` tool to fetch walking directions
            from the Google Directions API based on the user's origin and destination.
            """;

  protected WalkAgent(ChatModel chatModel, WalkingDirectionsTool walkingDirectionsTool) {
    super(SYSTEM_MESSAGE, chatModel);
    registerTools(walkingDirectionsTool);
  }
}
