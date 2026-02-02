package com.travelaide.api.serpapi.hotels;

import com.travelaide.langchain.AgentTool;
import com.travelaide.utils.jsonschema.JsonSchemaUtils;
import dev.langchain4j.agent.tool.ToolSpecification;
import java.util.List;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@CustomLog
@Component
@RequiredArgsConstructor
public class SerpApiHotelTool implements AgentTool<List<CleanedHotel>, HotelSearchParams> {

  private final SerpApiHotelClient client;

  @Override
  public ToolSpecification toSpecification() {
    return ToolSpecification.builder()
        .name("serpApiHotelSearch")
        .description("Search hotels using SerpAPI Google Hotels engine")
        .parameters(JsonSchemaUtils.buildObjectSchema(HotelSearchParams.class))
        .build();
  }

  @Override
  public List<CleanedHotel> execute(HotelSearchParams args, String conversationId) {
    log.info(
        "[SerpAPI] Executing hotel search: query='{}', checkIn='{}', checkOut='{}', adults={}",
        args.getQuery(),
        args.getCheckInDate(),
        args.getCheckOutDate(),
        args.getAdults());

    try {

      return client.getCleanHotels(args);
    } catch (Exception e) {
      log.error("[SerpAPI] Error during hotel search", e);
      throw new RuntimeException("Failed to search hotels: " + e.getMessage(), e);
    }
  }
}
