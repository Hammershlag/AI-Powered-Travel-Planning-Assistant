package com.travelaide.api.googleDirections;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public abstract class GoogleDirectionsClient {

  @Value("${GOOGLE_DIRECTIONS_API_KEY:secret}")
  protected String apiKey;

  protected static final String BASE_URL = "https://maps.googleapis.com/maps/api/directions/json";
  protected final HttpClient httpClient = HttpClient.newHttpClient();
  protected final ObjectMapper objectMapper = new ObjectMapper();

  protected abstract TravelMode getTravelMode();

  public GoogleDirectionsResponse getDirections(GoogleDirectionsParams request) {
    UriComponentsBuilder b =
        UriComponentsBuilder.fromUriString(BASE_URL)
            .queryParam("origin", request.getOrigin())
            .queryParam("destination", request.getDestination())
            .queryParam("mode", getTravelMode())
            .queryParam("key", apiKey)
            .queryParam("language", request.getLanguage())
            .queryParam("units", request.getUnits());

    if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
      b.queryParam("waypoints", String.join("|", request.getWaypoints()));
    }

    if (request.getAvoid() != null && !request.getAvoid().isEmpty()) {
      b.queryParam(
          "avoid",
          request.getAvoid().stream()
              .map(a -> a.name().toLowerCase())
              .collect(Collectors.joining("|")));
    }

    if (request.isAlternatives()) {
      b.queryParam("alternatives", "true");
    }

    try {
      HttpRequest httpRequest =
          HttpRequest.newBuilder().uri(URI.create(b.toUriString())).GET().build();

      System.out.println(httpRequest.toString());
      HttpResponse<String> response =
          httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

      Map<String, Object> raw = objectMapper.readValue(response.body(), Map.class);
      return simplify(raw, request.getMaxRoutes());
    } catch (IOException | InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Failed to fetch directions from Google Maps API", e);
    }
  }

  @SuppressWarnings("unchecked")
  private GoogleDirectionsResponse simplify(Map<String, Object> raw, Integer maxRoutes) {
    GoogleDirectionsResponse resp = new GoogleDirectionsResponse();
    String status = (String) raw.getOrDefault("status", "UNKNOWN");
    resp.setStatus(status);

    if (!"OK".equals(status)) {
      String errorMessage = (String) raw.get("error_message");
      resp.setError(errorMessage);
      return resp;
    }

    List<Map<String, Object>> routes = (List<Map<String, Object>>) raw.get("routes");
    List<GoogleDirectionsResponse.Route> simplifiedRoutes = new ArrayList<>();

    for (int i = 0; i < routes.size(); i++) {
      if (maxRoutes != null && i >= maxRoutes) break;
      Map<String, Object> route = routes.get(i);
      GoogleDirectionsResponse.Route r = new GoogleDirectionsResponse.Route();
      r.setSummary((String) route.getOrDefault("summary", ""));
      List<Map<String, Object>> legs = (List<Map<String, Object>>) route.get("legs");
      List<GoogleDirectionsResponse.Leg> legList = new ArrayList<>();

      if (legs != null) {
        for (Map<String, Object> leg : legs) {
          GoogleDirectionsResponse.Leg l = new GoogleDirectionsResponse.Leg();
          l.setOrigin((String) leg.getOrDefault("start_address", ""));
          l.setDestination((String) leg.getOrDefault("end_address", ""));
          l.setDepartureTime(extractTime(leg.get("departure_time")));
          l.setArrivalTime(extractTime(leg.get("arrival_time")));
          l.setDuration(extractText(leg.get("duration")));
          l.setDistance(extractText(leg.get("distance")));
          List<Map<String, Object>> steps = (List<Map<String, Object>>) leg.get("steps");
          List<GoogleDirectionsResponse.Step> stepList = new ArrayList<>();

          if (steps != null) {
            for (Map<String, Object> step : steps) {
              GoogleDirectionsResponse.Step s = new GoogleDirectionsResponse.Step();
              s.setInstruction((String) step.getOrDefault("html_instructions", ""));
              s.setDuration(extractText(step.get("duration")));
              s.setDistance(extractText(step.get("distance")));
              s.setTravelMode((String) step.getOrDefault("travel_mode", ""));
              stepList.add(s);
            }
          }
          l.setSteps(stepList);
          legList.add(l);
        }
      }
      r.setLegs(legList);
      simplifiedRoutes.add(r);
    }

    resp.setRoutes(simplifiedRoutes);
    return resp;
  }

  private String extractText(Object obj) {
    if (obj instanceof Map) {
      return (String) ((Map<?, ?>) obj).getOrDefault("text", null);
    }
    return "";
  }

  private String extractTime(Object obj) {
    if (obj instanceof Map) {
      return (String) ((Map<?, ?>) obj).getOrDefault("text", null);
    }
    return "";
  }
}
