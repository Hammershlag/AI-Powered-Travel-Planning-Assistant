package com.travelaide.api.linkup;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.travelaide.utils.jsonschema.JsonSchemaUtils;
import dev.langchain4j.agent.tool.ToolSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkupSearchToolTest {

  @Mock private LinkupClient linkupClient;

  private LinkupSearchTool linkupSearchTool;
  private final String conversationId = "conversationId";

  @BeforeEach
  void setUp() {
    linkupSearchTool = new LinkupSearchTool(linkupClient);
  }

  @Test
  void constructor_shouldInitializeWithLinkupClient() {
    // When
    LinkupSearchTool tool = new LinkupSearchTool(linkupClient);

    // Then
    assertNotNull(tool);
  }

  @Test
  void toSpecification_shouldReturnCorrectToolSpecification() {
    // When
    ToolSpecification spec = linkupSearchTool.toSpecification();

    // Then
    assertNotNull(spec);
    assertEquals("linkupSearch", spec.name());
    assertEquals(
        "Search the web using Linkup API and return either sourced answer or raw search results",
        spec.description());
    assertNotNull(spec.parameters());
  }

  @Test
  void toSpecification_shouldIncludeArgsParameters() {
    // When
    ToolSpecification spec = linkupSearchTool.toSpecification();

    // Then
    assertNotNull(spec);
    assertNotNull(spec.parameters());
  }

  @Test
  void execute_shouldCallLinkupClientWithCorrectParameters() {
    // Given
    Args args = new Args();
    args.q = "best restaurants in Paris";
    args.depth = Depth.DEEP;
    args.outputType = OutputType.SOURCED_ANSWER;

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();
    mockResponse.setAnswer("Test answer");

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils
          .when(() -> JsonSchemaUtils.toJson(any()))
          .thenReturn("{\"answer\":\"Test answer\"}");

      // When
      linkupSearchTool.execute(args, conversationId);

      // Then
      verify(linkupClient).search("best restaurants in Paris", "standard", "sourcedAnswer");
    }
  }

  @Test
  void execute_shouldAlwaysUseStandardDepth() {
    // Given
    Args args = new Args();
    args.q = "test query";
    args.depth = Depth.DEEP;

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils.when(() -> JsonSchemaUtils.toJson(any())).thenReturn("{}");

      // When
      linkupSearchTool.execute(args, conversationId);

      // Then - Should use "standard" regardless of args.depth
      verify(linkupClient).search(eq("test query"), eq("standard"), anyString());
    }
  }

  @Test
  void execute_shouldAlwaysUseSourcedAnswerOutputType() {
    // Given
    Args args = new Args();
    args.q = "test query";
    args.outputType = OutputType.SEARCH_RESULTS;

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils.when(() -> JsonSchemaUtils.toJson(any())).thenReturn("{}");

      // When
      linkupSearchTool.execute(args, conversationId);

      // Then - Should use "sourcedAnswer" regardless of args.outputType
      verify(linkupClient).search(anyString(), anyString(), eq("sourcedAnswer"));
    }
  }

  @Test
  void execute_shouldReturnJsonStringFromResponse() {
    // Given
    Args args = new Args();
    args.q = "museums in Rome";

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();
    mockResponse.setAnswer("Rome has many famous museums");

    LinkupClient.Source source = new LinkupClient.Source();
    source.setName("Travel Guide");
    source.setUrl("https://example.com");
    source.setSnippet("Rome museums snippet");
    mockResponse.setSources(new LinkupClient.Source[] {source});

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    String expectedJson = "{\"answer\":\"Rome has many famous museums\",\"sources\":[...]}";

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils.when(() -> JsonSchemaUtils.toJson(mockResponse)).thenReturn(expectedJson);

      // When
      String result = linkupSearchTool.execute(args, conversationId);

      // Then
      assertEquals(expectedJson, result);
      mockedUtils.verify(() -> JsonSchemaUtils.toJson(mockResponse));
    }
  }

  @Test
  void execute_shouldHandleEmptyQuery() {
    // Given
    Args args = new Args();
    args.q = "";

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils.when(() -> JsonSchemaUtils.toJson(any())).thenReturn("{}");

      // When
      String result = linkupSearchTool.execute(args, conversationId);

      // Then
      assertNotNull(result);
      verify(linkupClient).search("", "standard", "sourcedAnswer");
    }
  }

  @Test
  void execute_shouldHandleNullDepthAndOutputType() {
    // Given
    Args args = new Args();
    args.q = "test query";
    args.depth = null;
    args.outputType = null;

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils.when(() -> JsonSchemaUtils.toJson(any())).thenReturn("{}");

      // When
      String result = linkupSearchTool.execute(args, conversationId);

      // Then
      assertNotNull(result);
      verify(linkupClient).search("test query", "standard", "sourcedAnswer");
    }
  }

  @Test
  void execute_shouldHandleResponseWithoutSources() {
    // Given
    Args args = new Args();
    args.q = "query without sources";

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();
    mockResponse.setAnswer("Answer without sources");
    mockResponse.setSources(null);

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils
          .when(() -> JsonSchemaUtils.toJson(mockResponse))
          .thenReturn("{\"answer\":\"Answer without sources\"}");

      // When
      String result = linkupSearchTool.execute(args, conversationId);

      // Then
      assertNotNull(result);
      assertEquals("{\"answer\":\"Answer without sources\"}", result);
    }
  }

  @Test
  void execute_shouldHandleResponseWithEmptySources() {
    // Given
    Args args = new Args();
    args.q = "query with empty sources";

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();
    mockResponse.setAnswer("Answer");
    mockResponse.setSources(new LinkupClient.Source[0]);

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils
          .when(() -> JsonSchemaUtils.toJson(mockResponse))
          .thenReturn("{\"answer\":\"Answer\",\"sources\":[]}");

      // When
      String result = linkupSearchTool.execute(args, conversationId);

      // Then
      assertNotNull(result);
      assertTrue(result.contains("sources"));
    }
  }

  @Test
  void execute_shouldHandleMultipleSearches() {
    // Given
    Args args1 = new Args();
    args1.q = "first query";

    Args args2 = new Args();
    args2.q = "second query";

    LinkupClient.SearchResponse response1 = new LinkupClient.SearchResponse();
    response1.setAnswer("First answer");

    LinkupClient.SearchResponse response2 = new LinkupClient.SearchResponse();
    response2.setAnswer("Second answer");

    when(linkupClient.search("first query", "standard", "sourcedAnswer")).thenReturn(response1);
    when(linkupClient.search("second query", "standard", "sourcedAnswer")).thenReturn(response2);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils
          .when(() -> JsonSchemaUtils.toJson(response1))
          .thenReturn("{\"answer\":\"First answer\"}");
      mockedUtils
          .when(() -> JsonSchemaUtils.toJson(response2))
          .thenReturn("{\"answer\":\"Second answer\"}");

      // When
      String result1 = linkupSearchTool.execute(args1, conversationId);
      String result2 = linkupSearchTool.execute(args2, conversationId);

      // Then
      assertEquals("{\"answer\":\"First answer\"}", result1);
      assertEquals("{\"answer\":\"Second answer\"}", result2);
      verify(linkupClient).search("first query", "standard", "sourcedAnswer");
      verify(linkupClient).search("second query", "standard", "sourcedAnswer");
    }
  }

  @Test
  void execute_shouldHandleSpecialCharactersInQuery() {
    // Given
    Args args = new Args();
    args.q = "café & restaurant €100";

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();
    mockResponse.setAnswer("Special chars answer");

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils.when(() -> JsonSchemaUtils.toJson(any())).thenReturn("{}");

      // When
      linkupSearchTool.execute(args, conversationId);

      // Then
      verify(linkupClient).search("café & restaurant €100", "standard", "sourcedAnswer");
    }
  }

  @Test
  void execute_shouldHandleLongQuery() {
    // Given
    Args args = new Args();
    args.q = "a".repeat(500);

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      mockedUtils.when(() -> JsonSchemaUtils.toJson(any())).thenReturn("{}");

      // When
      linkupSearchTool.execute(args, conversationId);

      // Then
      verify(linkupClient).search(eq(args.q), eq("standard"), eq("sourcedAnswer"));
    }
  }

  @Test
  void toSpecification_shouldBeConsistentAcrossMultipleCalls() {
    // When
    ToolSpecification spec1 = linkupSearchTool.toSpecification();
    ToolSpecification spec2 = linkupSearchTool.toSpecification();

    // Then
    assertEquals(spec1.name(), spec2.name());
    assertEquals(spec1.description(), spec2.description());
  }

  @Test
  void execute_shouldHandleResponseWithMultipleSources() {
    // Given
    Args args = new Args();
    args.q = "test query";

    LinkupClient.SearchResponse mockResponse = new LinkupClient.SearchResponse();
    mockResponse.setAnswer("Answer with sources");

    LinkupClient.Source source1 = new LinkupClient.Source();
    source1.setName("Source 1");
    source1.setUrl("https://example1.com");

    LinkupClient.Source source2 = new LinkupClient.Source();
    source2.setName("Source 2");
    source2.setUrl("https://example2.com");

    mockResponse.setSources(new LinkupClient.Source[] {source1, source2});

    when(linkupClient.search(anyString(), anyString(), anyString())).thenReturn(mockResponse);

    try (MockedStatic<JsonSchemaUtils> mockedUtils = mockStatic(JsonSchemaUtils.class)) {
      String expectedJson =
          "{\"answer\":\"Answer with sources\",\"sources\":[{\"name\":\"Source 1\"},{\"name\":\"Source 2\"}]}";
      mockedUtils.when(() -> JsonSchemaUtils.toJson(mockResponse)).thenReturn(expectedJson);

      // When
      String result = linkupSearchTool.execute(args, conversationId);

      // Then
      assertNotNull(result);
      assertTrue(result.contains("Source 1"));
      assertTrue(result.contains("Source 2"));
    }
  }
}
