package com.travelaide.api.googleDirections;

import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoogleDirectionsResponse implements Serializable {

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Step implements Serializable {
    @SchemaDescription("HTML-formatted turn-by-turn instruction for this step.")
    private String instruction;

    @SchemaDescription("Estimated time to complete this step (e.g., '2 mins').")
    private String duration;

    @SchemaDescription("Distance covered in this step (e.g., '0.5 km').")
    private String distance;

    @SchemaDescription("Mode of transportation for this step (e.g., 'BICYCLING', 'WALKING').")
    private String travelMode;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Leg implements Serializable {
    @SchemaDescription("Starting address or location name for this leg of the journey.")
    private String origin;

    @SchemaDescription("Ending address or location name for this leg of the journey.")
    private String destination;

    @SchemaDescription("Departure time for this leg (if applicable).")
    private String departureTime;

    @SchemaDescription("Arrival time for this leg (if applicable).")
    private String arrivalTime;

    @SchemaDescription("Total estimated travel time for this leg (e.g., '15 mins').")
    private String duration;

    @SchemaDescription("Total distance covered in this leg (e.g., '2.3 km').")
    private String distance;

    @SchemaDescription("List of turn-by-turn navigation steps for this leg.")
    private List<Step> steps;
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Route implements Serializable {
    @SchemaDescription("Short description of the route (e.g., main roads taken).")
    private String summary;

    @SchemaDescription("List of legs that make up this route (origin to waypoints to destination).")
    private List<Leg> legs;
  }

  @SchemaDescription("API response status ('OK', 'ZERO_RESULTS', 'REQUEST_DENIED', etc.).")
  private String status;

  @SchemaDescription("Error message if the request failed, null otherwise.")
  private String error;

  @SchemaDescription("List of possible routes from origin to destination.")
  private List<Route> routes;
}
