package com.travelaide.api.linkup;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OutputTypeTest {

  @Test
  void shouldHaveSearchResultsValue() {
    // When
    OutputType outputType = OutputType.SEARCH_RESULTS;

    // Then
    assertNotNull(outputType);
    assertEquals("SEARCH_RESULTS", outputType.name());
  }

  @Test
  void shouldHaveSourcedAnswerValue() {
    // When
    OutputType outputType = OutputType.SOURCED_ANSWER;

    // Then
    assertNotNull(outputType);
    assertEquals("SOURCED_ANSWER", outputType.name());
  }

  @Test
  void shouldHaveExactlyTwoValues() {
    // When
    OutputType[] values = OutputType.values();

    // Then
    assertNotNull(values);
    assertEquals(2, values.length);
  }

  @Test
  void valuesShouldContainSearchResults() {
    // When
    OutputType[] values = OutputType.values();

    // Then
    assertTrue(contains(values, OutputType.SEARCH_RESULTS));
  }

  @Test
  void valuesShouldContainSourcedAnswer() {
    // When
    OutputType[] values = OutputType.values();

    // Then
    assertTrue(contains(values, OutputType.SOURCED_ANSWER));
  }

  @Test
  void valueOfShouldReturnSearchResults() {
    // When
    OutputType outputType = OutputType.valueOf("SEARCH_RESULTS");

    // Then
    assertEquals(OutputType.SEARCH_RESULTS, outputType);
  }

  @Test
  void valueOfShouldReturnSourcedAnswer() {
    // When
    OutputType outputType = OutputType.valueOf("SOURCED_ANSWER");

    // Then
    assertEquals(OutputType.SOURCED_ANSWER, outputType);
  }

  @Test
  void valueOfShouldThrowExceptionForInvalidValue() {
    // When & Then
    assertThrows(IllegalArgumentException.class, () -> OutputType.valueOf("INVALID_TYPE"));
  }

  @Test
  void valueOfShouldThrowExceptionForNullValue() {
    // When & Then
    assertThrows(NullPointerException.class, () -> OutputType.valueOf(null));
  }

  @Test
  void valueOfShouldBeCaseSensitive() {
    // When & Then
    assertThrows(IllegalArgumentException.class, () -> OutputType.valueOf("search_results"));
    assertThrows(IllegalArgumentException.class, () -> OutputType.valueOf("Search_Results"));
  }

  @Test
  void enumValuesShouldBeComparable() {
    // When
    int comparison = OutputType.SEARCH_RESULTS.compareTo(OutputType.SOURCED_ANSWER);

    // Then
    assertTrue(comparison < 0); // SEARCH_RESULTS comes before SOURCED_ANSWER
  }

  @Test
  void enumValuesShouldHaveCorrectOrdinal() {
    // Then
    assertEquals(0, OutputType.SEARCH_RESULTS.ordinal());
    assertEquals(1, OutputType.SOURCED_ANSWER.ordinal());
  }

  @Test
  void enumValuesShouldBeEqualToThemselves() {
    // Then
    assertEquals(OutputType.SEARCH_RESULTS, OutputType.SEARCH_RESULTS);
    assertEquals(OutputType.SOURCED_ANSWER, OutputType.SOURCED_ANSWER);
  }

  @Test
  void enumValuesShouldNotBeEqualToEachOther() {
    // Then
    assertNotEquals(OutputType.SEARCH_RESULTS, OutputType.SOURCED_ANSWER);
  }

  @Test
  void enumValuesShouldHaveConsistentHashCode() {
    // When
    int hashCode1 = OutputType.SEARCH_RESULTS.hashCode();
    int hashCode2 = OutputType.SEARCH_RESULTS.hashCode();

    // Then
    assertEquals(hashCode1, hashCode2);
  }

  @Test
  void enumValuesShouldHaveDifferentHashCodes() {
    // When
    int hashCode1 = OutputType.SEARCH_RESULTS.hashCode();
    int hashCode2 = OutputType.SOURCED_ANSWER.hashCode();

    // Then
    assertNotEquals(hashCode1, hashCode2);
  }

  @Test
  void toStringShouldReturnEnumName() {
    // Then
    assertEquals("SEARCH_RESULTS", OutputType.SEARCH_RESULTS.toString());
    assertEquals("SOURCED_ANSWER", OutputType.SOURCED_ANSWER.toString());
  }

  @Test
  void enumCanBeUsedInSwitchStatement() {
    // Given
    OutputType outputType = OutputType.SEARCH_RESULTS;

    // When
    String result =
        switch (outputType) {
          case SEARCH_RESULTS -> "search";
          case SOURCED_ANSWER -> "answer";
        };

    // Then
    assertEquals("search", result);
  }

  @Test
  void valuesArrayShouldBeIndependent() {
    // Given
    OutputType[] values1 = OutputType.values();
    OutputType[] values2 = OutputType.values();

    // When
    values1[0] = null;

    // Then
    assertNull(values1[0]);
    assertNotNull(values2[0]);
  }

  private boolean contains(OutputType[] values, OutputType target) {
    for (OutputType value : values) {
      if (value == target) {
        return true;
      }
    }
    return false;
  }
}
