package com.travelaide.api.serpapi.hotels;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SerpApiHotelClient {

  private static final String BASE_URL = "https://serpapi.com/search.json";
  private static final String ENGINE = "google_hotels";

  private final String apiKey;
  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;

  public SerpApiHotelClient(@Value("${SERPAPI_KEY_HOTELS:secret}") String apiKey) {
    if (apiKey == null || apiKey.isEmpty()) {
      throw new IllegalArgumentException("API key is required");
    }
    this.apiKey = apiKey;
    this.httpClient = HttpClient.newHttpClient();
    this.objectMapper = new ObjectMapper();
  }

  public HotelSearchResponse searchHotels(HotelSearchParams params)
      throws IOException, InterruptedException {
    String url = buildUrl(params);
    System.out.println("Request URL: " + url);

    HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 200) {
      throw new IOException("API request failed with status: " + response.statusCode());
    }

    return objectMapper.readValue(response.body(), HotelSearchResponse.class);
  }

  public List<CleanedHotel> getCleanHotels(HotelSearchParams params) {
    try {
      HotelSearchResponse response = searchHotels(params);
      return cleanHotelData(response);
    } catch (Exception e) {
      System.err.println("Error fetching hotels: " + e.getMessage());
      return new ArrayList<>();
    }
  }

  private List<CleanedHotel> cleanHotelData(HotelSearchResponse response) {
    List<CleanedHotel> cleanedData = new ArrayList<>();

    if (response.getProperties() == null) {
      return cleanedData;
    }

    for (HotelProperty property : response.getProperties()) {
      if (property.getLink() == null
          || property.getLink().isEmpty()
          || (property.getRatePerNight() == null && property.getTotalRate() == null)) {
        continue;
      }
      CleanedHotel hotel = new CleanedHotel();
      hotel.setName(property.getName());
      hotel.setUrl(property.getLink());

      if (property.getRatePerNight() != null) {
        hotel.setRatePerNight(property.getRatePerNight().getLowest());
      }

      if (property.getTotalRate() != null) {
        hotel.setTotalRate(property.getTotalRate().getLowest());
      }

      hotel.setRating(property.getRating() != null ? property.getRating() : "N/A");
      hotel.setCheckInTime(property.getCheckInTime());
      hotel.setCheckOutTime(property.getCheckOutTime());
      hotel.setGpsCoordinates(property.getGpsCoordinates());

      cleanedData.add(hotel);
    }

    return cleanedData;
  }

  private String buildUrl(HotelSearchParams params) {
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

  private Map<String, String> getQueryParams(HotelSearchParams params) {
    Map<String, String> queryParams = new HashMap<>();
    queryParams.put("engine", ENGINE);
    queryParams.put("api_key", apiKey);
    queryParams.put("q", params.getQuery());
    queryParams.put("check_in_date", params.getCheckInDate());
    queryParams.put("check_out_date", params.getCheckOutDate());
    queryParams.put("adults", String.valueOf(params.getAdults()));
    queryParams.put("currency", params.getCurrency().toString());
    queryParams.put("gl", params.getGl().toString());
    queryParams.put("hl", params.getHl().toString());

    if (params.getVacationRentals()) {
      queryParams.put("vacation_rentals", "true");
    }
    return queryParams;
  }
}
