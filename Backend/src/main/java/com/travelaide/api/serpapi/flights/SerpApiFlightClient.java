package com.travelaide.api.serpapi.flights;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Component
public class SerpApiFlightClient {

  private static final String BASE_URL = "https://serpapi.com/search.json";
  private static final String ENGINE = "google_flights";

  private final String apiKey;
  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;

  public SerpApiFlightClient(@Value("${SERPAPI_KEY_FLIGHTS:secret}") String apiKey) {
    if (apiKey == null || apiKey.isEmpty()) {
      throw new IllegalArgumentException("API key is required");
    }
    this.apiKey = apiKey;
    this.httpClient = HttpClient.newHttpClient();
    this.objectMapper = new ObjectMapper();
  }

  public FlightSearchResponse searchFlights(FlightSearchParams params)
      throws IOException, InterruptedException {
    String url = buildUrl(params);
    System.out.println("Request URL: " + url);

    HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 200) {
      throw new IOException("API request failed with status: " + response.statusCode());
    }

    return objectMapper.readValue(response.body(), FlightSearchResponse.class);
  }

  private String buildUrl(FlightSearchParams params) {
    Map<String, String> queryParams = getQueryParams(params);

    StringBuilder urlBuilder = new StringBuilder(BASE_URL + "?");
    queryParams.forEach(
        (key, value) -> {
          if (value != null && !value.isEmpty()) {
            urlBuilder
                .append(key)
                .append("=")
                .append(URLEncoder.encode(value, StandardCharsets.UTF_8))
                .append("&");
          }
        });

    return urlBuilder.substring(0, urlBuilder.length() - 1);
  }

  private Map<String, String> getQueryParams(FlightSearchParams params) {
    Map<String, String> queryParams = new HashMap<>();
    queryParams.put("engine", ENGINE);
    queryParams.put("api_key", apiKey);
    queryParams.put("departure_id", params.getDepartureId());
    queryParams.put("arrival_id", params.getArrivalId());
    queryParams.put("outbound_date", params.getOutboundDate());

    if (params.getReturnDate() != null && !params.getReturnDate().isEmpty()) {
      queryParams.put("return_date", params.getReturnDate());
    }

    if (params.getGl() != null && !params.getGl().isEmpty()) {
      queryParams.put("gl", params.getGl());
    }

    if (params.getHl() != null && !params.getHl().isEmpty()) {
      queryParams.put("hl", params.getHl());
    }

    if (params.getCurrency() != null && !params.getCurrency().isEmpty()) {
      queryParams.put("currency", params.getCurrency());
    }

    if (params.getType() != null) {
      queryParams.put("type", String.valueOf(params.getType()));
    }

    if (params.getTravelClass() != null) {
      queryParams.put("travel_class", String.valueOf(params.getTravelClass()));
    }

    if (params.getAdults() != null && params.getAdults() > 0) {
      queryParams.put("adults", String.valueOf(params.getAdults()));
    }

    if (params.getChildren() != null && params.getChildren() > 0) {
      queryParams.put("children", String.valueOf(params.getChildren()));
    }

    if (params.getInfantsInSeat() != null && params.getInfantsInSeat() > 0) {
      queryParams.put("infants_in_seat", String.valueOf(params.getInfantsInSeat()));
    }

    if (params.getInfantsOnLap() != null && params.getInfantsOnLap() > 0) {
      queryParams.put("infants_on_lap", String.valueOf(params.getInfantsOnLap()));
    }

    if (params.getSortBy() != null) {
      queryParams.put("sort_by", String.valueOf(params.getSortBy()));
    }

    if (params.getStops() != null) {
      queryParams.put("stops", String.valueOf(params.getStops()));
    }

    if (params.getExcludeAirlines() != null && !params.getExcludeAirlines().isEmpty()) {
      queryParams.put("exclude_airlines", params.getExcludeAirlines());
    }

    if (params.getIncludeAirlines() != null && !params.getIncludeAirlines().isEmpty()) {
      queryParams.put("include_airlines", params.getIncludeAirlines());
    }

    if (params.getBags() != null && params.getBags() > 0) {
      queryParams.put("bags", String.valueOf(params.getBags()));
    }

    if (params.getMaxPrice() != null && params.getMaxPrice() > 0) {
      queryParams.put("max_price", String.valueOf(params.getMaxPrice()));
    }

    if (params.getOutboundTimes() != null && !params.getOutboundTimes().isEmpty()) {
      queryParams.put("outbound_times", params.getOutboundTimes());
    }

    if (params.getReturnTimes() != null && !params.getReturnTimes().isEmpty()) {
      queryParams.put("return_times", params.getReturnTimes());
    }

    if (params.getEmissions() != null) {
      queryParams.put("emissions", String.valueOf(params.getEmissions()));
    }

    if (params.getLayoverDuration() != null && !params.getLayoverDuration().isEmpty()) {
      queryParams.put("layover_duration", params.getLayoverDuration());
    }

    if (params.getExcludeConns() != null && !params.getExcludeConns().isEmpty()) {
      queryParams.put("exclude_conns", params.getExcludeConns());
    }

    if (params.getMaxDuration() != null && params.getMaxDuration() > 0) {
      queryParams.put("max_duration", String.valueOf(params.getMaxDuration()));
    }

    if (params.getShowHidden() != null && params.getShowHidden()) {
      queryParams.put("show_hidden", String.valueOf(params.getShowHidden()));
    }

    if (params.getDeepSearch() != null && params.getDeepSearch()) {
      queryParams.put("deep_search", String.valueOf(params.getDeepSearch()));
    }

    if (params.getMultiCityJson() != null && !params.getMultiCityJson().isEmpty()) {
      queryParams.put("multi_city_json", params.getMultiCityJson());
    }

    return queryParams;
  }
}
