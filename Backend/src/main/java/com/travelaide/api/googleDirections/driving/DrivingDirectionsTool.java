package com.travelaide.api.googleDirections.driving;

import com.travelaide.api.googleDirections.GoogleDirectionsParams;
import com.travelaide.api.googleDirections.GoogleDirectionsResponse;
import com.travelaide.langchain.AgentTool;
import com.travelaide.utils.jsonschema.JsonSchemaUtils;
import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class DrivingDirectionsTool
    implements AgentTool<GoogleDirectionsResponse, GoogleDirectionsParams> {

  private final DrivingDirectionsClient client;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("getDrivingDirections")
        .description(
            "Get driving directions between two locations using Google Maps. "
                + "Returns route information including duration, distance, and turn-by-turn driving instructions.")
        .parameters(JsonSchemaUtils.buildObjectSchema(GoogleDirectionsParams.class))
        .build();
  }

  @Override
  public GoogleDirectionsResponse execute(GoogleDirectionsParams args, String conversationId) {
    log.info(
        "[DrivingDirections] origin='{}', destination='{}'",
        args.getOrigin(),
        args.getDestination());
    try {
      return client.getDirections(args);
    } catch (Exception e) {
      log.error("[DrivingDirections] Error", e);
      throw new RuntimeException("Failed to get driving directions: " + e.getMessage(), e);
    }
  }
}
