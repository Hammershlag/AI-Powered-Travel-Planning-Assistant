package com.travelaide.api.googleDirections.bicycle;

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
public class BicycleDirectionsTool
    implements AgentTool<GoogleDirectionsResponse, GoogleDirectionsParams> {

  private final BicycleDirectionsClient client;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("getBicyclingDirections")
        .description(
            "Get directions for bicycle transportation between two locations using Google Maps. "
                + "Returns route information including duration, distance, and turn-by-turn bicycle instructions.")
        .parameters(JsonSchemaUtils.buildObjectSchema(GoogleDirectionsParams.class))
        .build();
  }

  @Override
  public GoogleDirectionsResponse execute(GoogleDirectionsParams args, String conversationId) {
    log.info(
        "[CyclingDirections] origin='{}', destination='{}'",
        args.getOrigin(),
        args.getDestination());
    try {
      return client.getDirections(args);
    } catch (Exception e) {
      log.error("[CyclingDirections] Error", e);
      throw new RuntimeException("Failed to get bicycle directions: " + e.getMessage(), e);
    }
  }
}
