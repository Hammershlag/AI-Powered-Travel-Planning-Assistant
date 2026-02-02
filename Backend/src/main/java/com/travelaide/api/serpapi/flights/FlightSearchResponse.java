package com.travelaide.api.serpapi.flights;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlightSearchResponse implements Serializable {

  @JsonProperty("search_metadata")
  @SchemaDescription("Metadata about the search query.")
  private SearchMetadata searchMetadata;

  @NullableField
  @SchemaDescription("Error message if any.")
  private String errorMessage;

  @JsonProperty("best_flights")
  @SchemaDescription("Returned best flight options.")
  private List<BestFlight> bestFlights;

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class SearchMetadata {
    private String status;

    @JsonProperty("google_flights_url")
    private String googleFlightsUrl;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class BestFlight {
    @SchemaDescription("Segments composing this direction.")
    private List<Flight> flights;

    @NullableField
    @SchemaDescription("Layover information between flights.")
    private List<Layover> layovers;

    @JsonProperty("total_duration")
    @SchemaDescription("Total duration in minutes.")
    private Integer totalDuration;

    @JsonProperty("carbon_emissions")
    @SchemaDescription("Carbon emissions info.")
    private CarbonEmissions carbonEmissions;

    @SchemaDescription("Price in selected currency.")
    private Integer price;

    @SchemaDescription("Trip type, e.g., 'Round trip'.")
    private String type;

    @NullableField
    @JsonProperty("airline_logo")
    @SchemaDescription("Airline logo URL.")
    private String airlineLogo;

    @NullableField
    @SchemaDescription("Extra notes/extensions.")
    private List<String> extensions;

    @NullableField
    @JsonProperty("booking_token")
    @SchemaDescription("Opaque token from SerpAPI.")
    private String departureToken;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Flight {
    @JsonProperty("departure_airport")
    @SchemaDescription("Departure airport details.")
    private AirportInfo departureAirport;

    @JsonProperty("arrival_airport")
    @SchemaDescription("Arrival airport details.")
    private AirportInfo arrivalAirport;

    @NullableField
    @SchemaDescription("Segment duration in minutes.")
    private Integer duration;

    @NullableField
    @SchemaDescription("Aircraft type.")
    private String airplane;

    @SchemaDescription("Airline name.")
    private String airline;

    @NullableField
    @JsonProperty("airline_logo")
    @SchemaDescription("Airline logo URL.")
    private String airlineLogo;

    @JsonProperty("travel_class")
    @SchemaDescription("Travel class name.")
    private String travelClass;

    @JsonProperty("flight_number")
    @SchemaDescription("Flight number, e.g., 'UA 1990'.")
    private String flightNumber;

    @NullableField
    @SchemaDescription("Legroom description.")
    private String legroom;

    @NullableField
    @SchemaDescription("Extra notes/extensions.")
    private List<String> extensions;

    @NullableField
    @JsonProperty("ticket_also_sold_by")
    @SchemaDescription("Ticket also sold by: list of airlines.")
    private List<String> ticketAlsoSoldBy;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Layover {
    @SchemaDescription("Duration of layover in minutes.")
    private Integer duration;

    @SchemaDescription("Name of layover airport.")
    private String name;

    @SchemaDescription("IATA code of layover airport.")
    private String id;

    @NullableField
    @SchemaDescription("Indicates if layover includes overnight stay.")
    private Boolean overnight;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class AirportInfo {
    @SchemaDescription("Airport name.")
    private String name;

    @SchemaDescription("Airport IATA code.")
    private String id;

    @SchemaDescription("Departure/arrival time in 'YYYY-MM-DD HH:mm'.")
    private String time;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class CarbonEmissions {
    @JsonProperty("this_flight")
    @SchemaDescription("Emissions for this flight in grams.")
    private Integer thisFlight;

    @JsonProperty("typical_for_this_route")
    @SchemaDescription("Typical emissions for the route in grams.")
    private Integer typicalForThisRoute;

    @JsonProperty("difference_percent")
    @SchemaDescription("Percent difference vs. typical.")
    private Integer differencePercent;
  }

}
