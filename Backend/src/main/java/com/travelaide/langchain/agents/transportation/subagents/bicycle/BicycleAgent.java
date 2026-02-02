package com.travelaide.langchain.agents.transportation.subagents.bicycle;

import com.travelaide.api.googleDirections.bicycle.BicycleDirectionsTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import com.travelaide.langchain.agents.transportation.subagents.DirectionsAgentResponse;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class BicycleAgent extends AbstractFormattedAgent<DirectionsAgentResponse> {
  public static final String SYSTEM_MESSAGE =
      """
            You are a Google Bicycling Service Agent. Use the `getBicyclingDirections` tool to fetch bicycling directions
            from the Google Directions API based on the user's origin and destination."
            """;

  protected BicycleAgent(ChatModel chatModel, BicycleDirectionsTool bicycleDirectionsTool) {
    super(SYSTEM_MESSAGE, chatModel);
    registerTools(bicycleDirectionsTool);
  }
}
