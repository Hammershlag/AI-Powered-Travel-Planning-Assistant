package com.travelaide.api.serpapi.flights;

import com.travelaide.langchain.AgentTool;
import com.travelaide.utils.jsonschema.JsonSchemaUtils;
import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@CustomLog
@Component
@RequiredArgsConstructor
public class SerpApiFlightTool implements AgentTool<FlightSearchResponse, FlightSearchParams> {

  private final SerpApiFlightClient client;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("serpApiFlightSearch")
        .description("Search flights using SerpAPI Google Flights engine")
        .parameters(JsonSchemaUtils.buildObjectSchema(FlightSearchParams.class))
        .build();
  }

  @Override
  public FlightSearchResponse execute(FlightSearchParams args, String conversationId) {
    log.info(
        "[SerpAPI] Executing flight search: from='{}', to='{}', outboundDate='{}', returnDate='{}', adults={}, children={}",
        args.getDepartureId(),
        args.getArrivalId(),
        args.getOutboundDate(),
        args.getReturnDate(),
        args.getAdults(),
        args.getChildren());

    try {
      FlightSearchResponse response = client.searchFlights(args);
      if (response.getErrorMessage() != null) {
        log.error(
            "[SerpAPI] Flight search returned with error message: {}", response.getErrorMessage());
      }
      return response;
    } catch (Exception e) {
      log.error("[SerpAPI] Error during flight search", e);
      throw new RuntimeException("Failed to search flights: " + e.getMessage(), e);
    }
  }
}
