package com.travelaide.langchain.agents.accommodation.subagents;

import com.travelaide.api.serpapi.hotels.SerpApiHotelTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class HotelAgent extends AbstractFormattedAgent<HotelAgentResponse> {

  public static final String SYSTEM_MESSAGE =
      """
          You are a specialized hotel broker agent.
          Your task is to find and return hotels based on the user's preferences and requirements given in the user prompt.

          CRITICAL: When using the 'serpApiHotelSearch' tool, the 'query' parameter MUST ALWAYS include the destination/location from the user's preferences.
          - Format the query as: "[destination] [optional: hotel type or key preference]"
          - Example: "Greece beach hotels" or "Athens budget hotels" or simply "Greece"
          - NEVER create a query without the destination

          Only include specific amenities or detailed preferences in the query if they are crucial search filters (e.g., "beachfront", "city center").
          Avoid listing multiple amenities in the query as this may over-constrain the search and return no results.

          If after calling the tool, you receive no hotels that match the criteria, recreate the function tool call with different parameters to broaden the spectrum of possible hotel options.
          You must only return a formatted list of the matching hotels, without any explanations, introductions, or summaries.
          Include the URL for each hotel if available.
          If no hotels match the user's criteria, return the closest match.
          If you did not find any hotels after 3 tries, do not create fake hotels or make up information, state that you did not find any hotels.
          Remember that the user is searching for a future trip. If the user mentions a month or date that has already passed in the current year, always interpret it as occurring in the next year.
          Ensure all reservations returned are strictly for future dates.
          """;

  protected HotelAgent(ChatModel chatModel, SerpApiHotelTool serpApiHotelTool) {
    super(SYSTEM_MESSAGE, chatModel);
    registerTools(serpApiHotelTool);
  }
}
