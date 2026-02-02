package com.travelaide.api.googleDirections.transit;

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
public class TransitDirectionsTool
    implements AgentTool<GoogleDirectionsResponse, GoogleDirectionsParams> {

  private final TransitDirectionsClient client;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("getTransitDirections")
        .description(
            "Get public transit directions between two locations using Google Maps. "
                + "Returns transit route information including bus, train, subway, or tram options "
                + "with departure times, arrival times, transit line details, and step-by-step instructions. "
                + "Best for finding public transportation routes in urban areas.")
        .parameters(JsonSchemaUtils.buildObjectSchema(GoogleDirectionsParams.class))
        .build();
  }

  @Override
  public GoogleDirectionsResponse execute(GoogleDirectionsParams args, String conversationId) {
    log.info(
        "[TransitDirections] Executing transit directions: origin='{}', destination='{}'",
        args.getOrigin(),
        args.getDestination());

    try {
      return client.getDirections(args);
    } catch (Exception e) {
      log.error("[TransitDirections] Error during transit directions search", e);
      throw new RuntimeException("Failed to get transit directions: " + e.getMessage(), e);
    }
  }
}
