package com.travelaide.langchain.agents.transportation.subagents.flight;

import com.travelaide.api.serpapi.flights.FlightSearchResponse;
import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightAgentResponse implements Serializable {
  @NullableField
  @SchemaDescription("If no flight information is provided, provide explanation in this field")
  public String message;

  @SchemaDescription("Complete answer with all necessary details for the flight")
  public FlightSearchResponse flightDetails;
}
