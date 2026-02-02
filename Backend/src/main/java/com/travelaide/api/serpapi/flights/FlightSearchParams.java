package com.travelaide.api.serpapi.flights;

import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightSearchParams implements Serializable {

  @SchemaDescription("The IATA code of the departure airport. Must be a valid IATA code.")
  private String departureId;

  @SchemaDescription("The IATA code of the arrival airport. Must be a valid IATA code.")
  private String arrivalId;

  @SchemaDescription("The date of the outbound flight in YYYY-MM-DD format.")
  private String outboundDate;

  @NullableField
  @SchemaDescription(
      "The date of the return flight in YYYY-MM-DD format. Required for round trips.")
  private String returnDate;

  @NullableField
  @SchemaDescription("The two-letter country code for localization (e.g. 'us').")
  private String gl;

  @NullableField
  @SchemaDescription("The two-letter language code for localization (e.g. 'en').")
  private String hl;

  @SchemaDescription("The currency code (e.g. 'USD').")
  private String currency = "USD";

  @SchemaDescription("Flight type: 1 - Round trip (default), 2 - One way, 3 - Multi-city.")
  private Integer type = 1;

  @SchemaDescription(
      "Travel class: 1 - Economy (default), 2 - Premium economy, 3 - Business, 4 - First.")
  private Integer travelClass = 1;

  @SchemaDescription("Number of adults (default: 1).")
  private Integer adults = 1;

  @NullableField
  @SchemaDescription("Number of children (default: 0).")
  private Integer children;

  @NullableField
  @SchemaDescription("Number of infants in seat (default: 0).")
  private Integer infantsInSeat;

  @NullableField
  @SchemaDescription("Number of infants on lap (default: 0).")
  private Integer infantsOnLap;

  @NullableField
  @SchemaDescription("Sorting option (implementation-specific; default: 1).")
  private Integer sortBy;

  @NullableField
  @SchemaDescription(
      "Stop preferences: 0 - any (default), 1 - nonstop, 2 - 1 stop or fewer, 3 - 2 stops or fewer.")
  private Integer stops;

  @NullableField
  @SchemaDescription("Comma-separated 2-character IATA airline codes to exclude (e.g. 'UA').")
  private String excludeAirlines;

  @NullableField
  @SchemaDescription("Comma-separated 2-character IATA airline codes to include.")
  private String includeAirlines;

  @NullableField
  @SchemaDescription("Number of carry-on bags (default: 0).")
  private Integer bags;

  @NullableField
  @SchemaDescription("Maximum ticket price, 0 means unlimited.")
  private Integer maxPrice;

  @NullableField
  @SchemaDescription("Outbound times range. '4,18' or '4,18,3,19' representing hour beginnings.")
  private String outboundTimes;

  @NullableField
  @SchemaDescription("Return times range. Only used for round trips (type=1).")
  private String returnTimes;

  @NullableField
  @SchemaDescription("Emissions preference: 0 - any (default), 1 - less emissions only.")
  private Integer emissions;

  @NullableField
  @SchemaDescription("Layover duration range in minutes, e.g. '90,330'.")
  private String layoverDuration;

  @NullableField
  @SchemaDescription("Comma-separated uppercase 3-letter airport codes to exclude as connections.")
  private String excludeConns;

  @SchemaDescription("Maximum flight duration in minutes (default: unlimited with 0).")
  private Integer maxDuration = 0;

  @SchemaDescription("Include hidden flights.")
  private Boolean showHidden = false;

  @SchemaDescription("Enable deep search.")
  private Boolean deepSearch = false;

  @NullableField
  @SchemaDescription("For multi-city flights (type=3), JSON string containing flight information.")
  private String multiCityJson;

}
