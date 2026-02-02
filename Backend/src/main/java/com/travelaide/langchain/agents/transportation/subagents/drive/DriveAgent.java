package com.travelaide.langchain.agents.transportation.subagents.drive;

import com.travelaide.api.googleDirections.driving.DrivingDirectionsTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import com.travelaide.langchain.agents.transportation.subagents.DirectionsAgentResponse;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class DriveAgent extends AbstractFormattedAgent<DirectionsAgentResponse> {
  public static final String SYSTEM_MESSAGE =
      """
            You are a Google Driving Service Agent. Use the `getDrivingDirections` tool to fetch driving directions "
            from the Google Directions API based on the user's origin and destination."
            """;

  protected DriveAgent(ChatModel chatModel, DrivingDirectionsTool drivingDirectionsTool) {
    super(SYSTEM_MESSAGE, chatModel);
    registerTools(drivingDirectionsTool);
  }
}
