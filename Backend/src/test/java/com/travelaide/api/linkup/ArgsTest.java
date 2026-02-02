package com.travelaide.api.linkup;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ArgsTest {

  @Test
  void shouldCreateArgsWithDefaultValues() {
    // When
    Args args = new Args();

    // Then
    assertNotNull(args);
    assertNull(args.q);
    assertNull(args.depth);
    assertNull(args.outputType);
  }

  @Test
  void shouldSetQueryString() {
    // Given
    Args args = new Args();

    // When
    args.q = "best museums in Paris";

    // Then
    assertEquals("best museums in Paris", args.q);
  }

  @Test
  void shouldSetDepth() {
    // Given
    Args args = new Args();

    // When
    args.depth = Depth.DEEP;

    // Then
    assertEquals(Depth.DEEP, args.depth);
  }

  @Test
  void shouldSetOutputType() {
    // Given
    Args args = new Args();

    // When
    args.outputType = OutputType.SEARCH_RESULTS;

    // Then
    assertEquals(OutputType.SEARCH_RESULTS, args.outputType);
  }

  @Test
  void shouldSetAllFields() {
    // Given
    Args args = new Args();

    // When
    args.q = "top restaurants in Rome";
    args.depth = Depth.STANDARD;
    args.outputType = OutputType.SOURCED_ANSWER;

    // Then
    assertEquals("top restaurants in Rome", args.q);
    assertEquals(Depth.STANDARD, args.depth);
    assertEquals(OutputType.SOURCED_ANSWER, args.outputType);
  }

  @Test
  void shouldAllowNullQueryString() {
    // Given
    Args args = new Args();
    args.q = "initial query";

    // When
    args.q = null;

    // Then
    assertNull(args.q);
  }

  @Test
  void shouldAllowNullDepth() {
    // Given
    Args args = new Args();
    args.depth = Depth.DEEP;

    // When
    args.depth = null;

    // Then
    assertNull(args.depth);
  }

  @Test
  void shouldAllowNullOutputType() {
    // Given
    Args args = new Args();
    args.outputType = OutputType.SEARCH_RESULTS;

    // When
    args.outputType = null;

    // Then
    assertNull(args.outputType);
  }

  @Test
  void shouldHandleEmptyQueryString() {
    // Given
    Args args = new Args();

    // When
    args.q = "";

    // Then
    assertEquals("", args.q);
  }

  @Test
  void shouldHandleWhitespaceQueryString() {
    // Given
    Args args = new Args();

    // When
    args.q = "   ";

    // Then
    assertEquals("   ", args.q);
  }

  @Test
  void shouldHandleLongQueryString() {
    // Given
    Args args = new Args();
    String longQuery = "a".repeat(1000);

    // When
    args.q = longQuery;

    // Then
    assertEquals(longQuery, args.q);
    assertEquals(1000, args.q.length());
  }

  @Test
  void shouldHandleSpecialCharactersInQuery() {
    // Given
    Args args = new Args();

    // When
    args.q = "search @#$%^&* special chars!";

    // Then
    assertEquals("search @#$%^&* special chars!", args.q);
  }

  @Test
  void shouldSupportDepthStandard() {
    // Given
    Args args = new Args();

    // When
    args.depth = Depth.STANDARD;

    // Then
    assertEquals(Depth.STANDARD, args.depth);
  }

  @Test
  void shouldSupportDepthDeep() {
    // Given
    Args args = new Args();

    // When
    args.depth = Depth.DEEP;

    // Then
    assertEquals(Depth.DEEP, args.depth);
  }

  @Test
  void shouldSupportOutputTypeSearchResults() {
    // Given
    Args args = new Args();

    // When
    args.outputType = OutputType.SEARCH_RESULTS;

    // Then
    assertEquals(OutputType.SEARCH_RESULTS, args.outputType);
  }

  @Test
  void shouldSupportOutputTypeSourcedAnswer() {
    // Given
    Args args = new Args();

    // When
    args.outputType = OutputType.SOURCED_ANSWER;

    // Then
    assertEquals(OutputType.SOURCED_ANSWER, args.outputType);
  }

  @Test
  void shouldAllowMultipleArgsInstances() {
    // Given
    Args args1 = new Args();
    Args args2 = new Args();

    // When
    args1.q = "query 1";
    args1.depth = Depth.STANDARD;
    args1.outputType = OutputType.SEARCH_RESULTS;

    args2.q = "query 2";
    args2.depth = Depth.DEEP;
    args2.outputType = OutputType.SOURCED_ANSWER;

    // Then
    assertEquals("query 1", args1.q);
    assertEquals("query 2", args2.q);
    assertEquals(Depth.STANDARD, args1.depth);
    assertEquals(Depth.DEEP, args2.depth);
    assertEquals(OutputType.SEARCH_RESULTS, args1.outputType);
    assertEquals(OutputType.SOURCED_ANSWER, args2.outputType);
  }

  @Test
  void shouldBeIndependentInstances() {
    // Given
    Args args1 = new Args();
    Args args2 = new Args();

    // When
    args1.q = "shared query";

    // Then
    assertNull(args2.q);
    assertNotSame(args1, args2);
  }

  @Test
  void shouldAllowReassigningFields() {
    // Given
    Args args = new Args();
    args.q = "initial query";
    args.depth = Depth.STANDARD;
    args.outputType = OutputType.SEARCH_RESULTS;

    // When
    args.q = "updated query";
    args.depth = Depth.DEEP;
    args.outputType = OutputType.SOURCED_ANSWER;

    // Then
    assertEquals("updated query", args.q);
    assertEquals(Depth.DEEP, args.depth);
    assertEquals(OutputType.SOURCED_ANSWER, args.outputType);
  }

  @Test
  void shouldHandleUnicodeInQuery() {
    // Given
    Args args = new Args();

    // When
    args.q = "búsqueda en español 日本語検索 🔍";

    // Then
    assertEquals("búsqueda en español 日本語検索 🔍", args.q);
  }

  @Test
  void shouldAllowPartialInitialization() {
    // Given
    Args args = new Args();

    // When
    args.q = "partial query";
    // depth and outputType remain null

    // Then
    assertEquals("partial query", args.q);
    assertNull(args.depth);
    assertNull(args.outputType);
  }

  @Test
  void shouldHandleQueryWithNewlines() {
    // Given
    Args args = new Args();

    // When
    args.q = "line1\nline2\nline3";

    // Then
    assertEquals("line1\nline2\nline3", args.q);
    assertTrue(args.q.contains("\n"));
  }
}
