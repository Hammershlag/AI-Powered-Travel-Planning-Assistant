package com.travelaide.api.linkup;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class LinkupClient {
  private static final String BASE_URL = "https://api.linkup.so/v1";
  private final String apiKey;
  private final RestTemplate restTemplate;

  public LinkupClient(@Value("${LINKUP_API_KEY:secret}") String apiKey) {
    this.apiKey = apiKey;
    this.restTemplate = new RestTemplate();
  }

  /**
   * Search using Linkup API
   *
   * @param query Search query string
   * @param depth "standard" or "deep"
   * @param outputType "searchResults" or "sourcedAnswer"
   * @return SearchResponse object
   */
  public SearchResponse search(String query, String depth, String outputType) {
    // Build request body
    Map<String, String> requestBody = new HashMap<>();
    requestBody.put("q", query);
    requestBody.put("depth", depth);
    requestBody.put("outputType", outputType);

    // Create headers
    HttpHeaders headers = createHeaders();

    // Create request entity
    HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

    // Make API call
    ResponseEntity<SearchResponse> response =
        restTemplate.exchange(BASE_URL + "/search", HttpMethod.POST, request, SearchResponse.class);

    return response.getBody();
  }

  public CreditsResponse getCreditsBalance() {
    HttpHeaders headers = createHeaders();
    HttpEntity<Void> request = new HttpEntity<>(headers);

    ResponseEntity<CreditsResponse> response =
        restTemplate.exchange(
            BASE_URL + "/credits/balance", HttpMethod.GET, request, CreditsResponse.class);

    return response.getBody();
  }

  private HttpHeaders createHeaders() {
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + apiKey);
    headers.set("Content-Type", "application/json");
    return headers;
  }

  // Response model classes
  @Setter
  @Getter
  public static class SearchResponse {
    private String answer;
    private Source[] sources;
  }

  @Setter
  @Getter
  public static class Source {
    private String name;
    private String url;
    private String snippet;
  }

  @Setter
  @Getter
  public static class CreditsResponse {
    private int balance;
  }
}
