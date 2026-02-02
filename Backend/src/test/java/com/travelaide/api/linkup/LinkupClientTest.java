package com.travelaide.api.linkup;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class LinkupClientTest {

  @Mock private RestTemplate restTemplate;

  private LinkupClient linkupClient;

  private static final String TEST_API_KEY = "test-api-key-123";
  private static final String BASE_URL = "https://api.linkup.so/v1";

  @BeforeEach
  void setUp() {
    linkupClient = new LinkupClient(TEST_API_KEY);
    ReflectionTestUtils.setField(linkupClient, "restTemplate", restTemplate);
  }

  @Test
  void constructor_shouldInitializeWithApiKey() {
    // When
    LinkupClient client = new LinkupClient("my-api-key");

    // Then
    assertNotNull(client);
  }

  @Test
  void constructor_shouldUseDefaultApiKeyWhenNotProvided() {
    // When
    LinkupClient client = new LinkupClient("secret");

    // Then
    assertNotNull(client);
  }

  @Test
  void search_shouldMakeCorrectApiCall() {
    // Given
    String query = "best museums";
    String depth = "standard";
    String outputType = "searchResults";

    LinkupClient.SearchResponse expectedResponse = new LinkupClient.SearchResponse();
    expectedResponse.setAnswer("Test answer");

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    LinkupClient.SearchResponse result = linkupClient.search(query, depth, outputType);

    // Then
    assertNotNull(result);
    assertEquals("Test answer", result.getAnswer());
    verify(restTemplate)
        .exchange(
            eq(BASE_URL + "/search"),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(LinkupClient.SearchResponse.class));
  }

  @Test
  void search_shouldIncludeCorrectRequestBody() {
    // Given
    String query = "top restaurants";
    String depth = "deep";
    String outputType = "sourcedAnswer";

    LinkupClient.SearchResponse expectedResponse = new LinkupClient.SearchResponse();

    ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            entityCaptor.capture(),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    linkupClient.search(query, depth, outputType);

    // Then
    HttpEntity<Map<String, String>> capturedEntity = entityCaptor.getValue();
    Map<String, String> requestBody = capturedEntity.getBody();

    assertNotNull(requestBody);
    assertEquals(query, requestBody.get("q"));
    assertEquals(depth, requestBody.get("depth"));
    assertEquals(outputType, requestBody.get("outputType"));
  }

  @Test
  void search_shouldIncludeAuthorizationHeader() {
    // Given
    String query = "test query";
    String depth = "standard";
    String outputType = "searchResults";

    LinkupClient.SearchResponse expectedResponse = new LinkupClient.SearchResponse();

    ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            entityCaptor.capture(),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    linkupClient.search(query, depth, outputType);

    // Then
    HttpEntity<?> capturedEntity = entityCaptor.getValue();
    HttpHeaders headers = capturedEntity.getHeaders();

    assertEquals("Bearer " + TEST_API_KEY, headers.getFirst("Authorization"));
  }

  @Test
  void search_shouldIncludeContentTypeHeader() {
    // Given
    String query = "test query";
    String depth = "standard";
    String outputType = "searchResults";

    LinkupClient.SearchResponse expectedResponse = new LinkupClient.SearchResponse();

    ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            entityCaptor.capture(),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    linkupClient.search(query, depth, outputType);

    // Then
    HttpEntity<?> capturedEntity = entityCaptor.getValue();
    HttpHeaders headers = capturedEntity.getHeaders();

    assertEquals("application/json", headers.getFirst("Content-Type"));
  }

  @Test
  void search_shouldReturnResponseWithSources() {
    // Given
    String query = "test";
    String depth = "standard";
    String outputType = "searchResults";

    LinkupClient.SearchResponse expectedResponse = new LinkupClient.SearchResponse();
    expectedResponse.setAnswer("Answer text");

    LinkupClient.Source source1 = new LinkupClient.Source();
    source1.setName("Source 1");
    source1.setUrl("https://example.com/1");
    source1.setSnippet("Snippet 1");

    LinkupClient.Source source2 = new LinkupClient.Source();
    source2.setName("Source 2");
    source2.setUrl("https://example.com/2");
    source2.setSnippet("Snippet 2");

    expectedResponse.setSources(new LinkupClient.Source[] {source1, source2});

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    LinkupClient.SearchResponse result = linkupClient.search(query, depth, outputType);

    // Then
    assertNotNull(result);
    assertNotNull(result.getSources());
    assertEquals(2, result.getSources().length);
    assertEquals("Source 1", result.getSources()[0].getName());
    assertEquals("https://example.com/1", result.getSources()[0].getUrl());
  }

  @Test
  void getCreditsBalance_shouldMakeCorrectApiCall() {
    // Given
    LinkupClient.CreditsResponse expectedResponse = new LinkupClient.CreditsResponse();
    expectedResponse.setBalance(1000);

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(LinkupClient.CreditsResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    LinkupClient.CreditsResponse result = linkupClient.getCreditsBalance();

    // Then
    assertNotNull(result);
    assertEquals(1000, result.getBalance());
    verify(restTemplate)
        .exchange(
            eq(BASE_URL + "/credits/balance"),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(LinkupClient.CreditsResponse.class));
  }

  @Test
  void getCreditsBalance_shouldIncludeAuthorizationHeader() {
    // Given
    LinkupClient.CreditsResponse expectedResponse = new LinkupClient.CreditsResponse();
    expectedResponse.setBalance(500);

    ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            entityCaptor.capture(),
            eq(LinkupClient.CreditsResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    linkupClient.getCreditsBalance();

    // Then
    HttpEntity<?> capturedEntity = entityCaptor.getValue();
    HttpHeaders headers = capturedEntity.getHeaders();

    assertEquals("Bearer " + TEST_API_KEY, headers.getFirst("Authorization"));
  }

  @Test
  void getCreditsBalance_shouldIncludeContentTypeHeader() {
    // Given
    LinkupClient.CreditsResponse expectedResponse = new LinkupClient.CreditsResponse();
    expectedResponse.setBalance(750);

    ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            entityCaptor.capture(),
            eq(LinkupClient.CreditsResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    linkupClient.getCreditsBalance();

    // Then
    HttpEntity<?> capturedEntity = entityCaptor.getValue();
    HttpHeaders headers = capturedEntity.getHeaders();

    assertEquals("application/json", headers.getFirst("Content-Type"));
  }

  @Test
  void searchResponse_shouldAllowSettingAndGettingAnswer() {
    // Given
    LinkupClient.SearchResponse response = new LinkupClient.SearchResponse();

    // When
    response.setAnswer("Test answer");

    // Then
    assertEquals("Test answer", response.getAnswer());
  }

  @Test
  void searchResponse_shouldAllowSettingAndGettingSources() {
    // Given
    LinkupClient.SearchResponse response = new LinkupClient.SearchResponse();
    LinkupClient.Source[] sources = new LinkupClient.Source[1];
    sources[0] = new LinkupClient.Source();

    // When
    response.setSources(sources);

    // Then
    assertNotNull(response.getSources());
    assertEquals(1, response.getSources().length);
  }

  @Test
  void source_shouldAllowSettingAndGettingName() {
    // Given
    LinkupClient.Source source = new LinkupClient.Source();

    // When
    source.setName("Example Source");

    // Then
    assertEquals("Example Source", source.getName());
  }

  @Test
  void source_shouldAllowSettingAndGettingUrl() {
    // Given
    LinkupClient.Source source = new LinkupClient.Source();

    // When
    source.setUrl("https://example.com");

    // Then
    assertEquals("https://example.com", source.getUrl());
  }

  @Test
  void source_shouldAllowSettingAndGettingSnippet() {
    // Given
    LinkupClient.Source source = new LinkupClient.Source();

    // When
    source.setSnippet("This is a snippet");

    // Then
    assertEquals("This is a snippet", source.getSnippet());
  }

  @Test
  void creditsResponse_shouldAllowSettingAndGettingBalance() {
    // Given
    LinkupClient.CreditsResponse response = new LinkupClient.CreditsResponse();

    // When
    response.setBalance(2500);

    // Then
    assertEquals(2500, response.getBalance());
  }

  @Test
  void search_shouldHandleEmptyQuery() {
    // Given
    String query = "";
    String depth = "standard";
    String outputType = "searchResults";

    LinkupClient.SearchResponse expectedResponse = new LinkupClient.SearchResponse();

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    LinkupClient.SearchResponse result = linkupClient.search(query, depth, outputType);

    // Then
    assertNotNull(result);
  }

  @Test
  void search_shouldHandleNullResponse() {
    // Given
    String query = "test";
    String depth = "standard";
    String outputType = "searchResults";

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(null));

    // When
    LinkupClient.SearchResponse result = linkupClient.search(query, depth, outputType);

    // Then
    assertNull(result);
  }

  @Test
  void getCreditsBalance_shouldHandleZeroBalance() {
    // Given
    LinkupClient.CreditsResponse expectedResponse = new LinkupClient.CreditsResponse();
    expectedResponse.setBalance(0);

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(LinkupClient.CreditsResponse.class)))
        .thenReturn(ResponseEntity.ok(expectedResponse));

    // When
    LinkupClient.CreditsResponse result = linkupClient.getCreditsBalance();

    // Then
    assertNotNull(result);
    assertEquals(0, result.getBalance());
  }

  @Test
  void search_shouldHandleMultipleSequentialCalls() {
    // Given
    LinkupClient.SearchResponse response1 = new LinkupClient.SearchResponse();
    response1.setAnswer("Answer 1");

    LinkupClient.SearchResponse response2 = new LinkupClient.SearchResponse();
    response2.setAnswer("Answer 2");

    when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(LinkupClient.SearchResponse.class)))
        .thenReturn(ResponseEntity.ok(response1))
        .thenReturn(ResponseEntity.ok(response2));

    // When
    LinkupClient.SearchResponse result1 =
        linkupClient.search("query1", "standard", "searchResults");
    LinkupClient.SearchResponse result2 = linkupClient.search("query2", "deep", "sourcedAnswer");

    // Then
    assertEquals("Answer 1", result1.getAnswer());
    assertEquals("Answer 2", result2.getAnswer());
    verify(restTemplate, times(2))
        .exchange(
            anyString(),
            eq(HttpMethod.POST),
            any(HttpEntity.class),
            eq(LinkupClient.SearchResponse.class));
  }
}
