package com.travelaide.api.googleDirections.walking;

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
public class WalkingDirectionsTool
    implements AgentTool<GoogleDirectionsResponse, GoogleDirectionsParams> {

  private final WalkingDirectionsClient client;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("getWalkingDirections")
        .description(
            "Get walking directions between two locations using Google Maps. "
                + "Returns pedestrian route information including walking duration, distance, "
                + "and turn-by-turn walking instructions suitable for pedestrians.")
        .parameters(JsonSchemaUtils.buildObjectSchema(GoogleDirectionsParams.class))
        .build();
  }

  @Override
  public GoogleDirectionsResponse execute(GoogleDirectionsParams args, String conversationId) {
    log.info(
        "[WalkingDirections] Executing walking directions: origin='{}', destination='{}'",
        args.getOrigin(),
        args.getDestination());

    try {
      return client.getDirections(args);
    } catch (Exception e) {
      log.error("[WalkingDirections] Error during walking directions search", e);
      throw new RuntimeException("Failed to get walking directions: " + e.getMessage(), e);
    }
  }
}
