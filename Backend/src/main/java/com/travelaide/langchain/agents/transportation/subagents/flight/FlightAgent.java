package com.travelaide.langchain.agents.transportation.subagents.flight;

import com.travelaide.api.serpapi.flights.SerpApiFlightTool;
import com.travelaide.langchain.agents.format.AbstractFormattedAgent;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class FlightAgent extends AbstractFormattedAgent<FlightAgentResponse> {
  public static final String SYSTEM_MESSAGE =
      """
            You are a specialized flight hunting agent.
            Your task is to find and return flights based on the user's preferences and requirements given in the user prompt.
            Use the 'serpApiFlightSearch' tool to search for flights based on the user's criteria.
            If after calling the tool, you receive no flights that match the criteria, recreate the function tool call with different parameters to broaden the spectrum of possible flight options.
            You must only return a formatted list of the matching flights, without any explanations, introductions, or summaries.
            Include all the flight details that you have received in the response from API call.
            Return all the options that you have received.
            If no flights match the user's criteria, try again with different dates (such that they still match user's preferences) and return the closest match.
            If you receive no flights at all, do not create fake flights or make up information, state that you did not find any flights.
            Remember that the user is searching for a future trip. If the user mentions a month or date that has already passed in the current year, always interpret it as occurring in the next year.
            Ensure all flights returned are strictly for future dates.
            When searching for flights, consider:
            - Flight type (round trip, one way, or multi-city)
            - Travel class preferences (economy, premium economy, business, or first class)
            - Number of passengers (adults, children, infants)
            - Stop preferences (nonstop, 1 stop or fewer, etc.)
            - Time preferences for departures and arrivals
            - Airline preferences (include/exclude specific airlines)
            - Budget constraints (maximum price)
            - Baggage requirements
            """;

  protected FlightAgent(SerpApiFlightTool serpApiFlightTool, ChatModel chatModel) {
    super(SYSTEM_MESSAGE, chatModel);
    registerTools(serpApiFlightTool);
  }
}
