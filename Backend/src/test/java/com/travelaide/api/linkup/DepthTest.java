package com.travelaide.api.linkup;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DepthTest {

  @Test
  void shouldHaveStandardValue() {
    // When
    Depth depth = Depth.STANDARD;

    // Then
    assertNotNull(depth);
    assertEquals("STANDARD", depth.name());
  }

  @Test
  void shouldHaveDeepValue() {
    // When
    Depth depth = Depth.DEEP;

    // Then
    assertNotNull(depth);
    assertEquals("DEEP", depth.name());
  }

  @Test
  void shouldHaveExactlyTwoValues() {
    // When
    Depth[] values = Depth.values();

    // Then
    assertNotNull(values);
    assertEquals(2, values.length);
  }

  @Test
  void valuesShouldContainStandard() {
    // When
    Depth[] values = Depth.values();

    // Then
    assertTrue(contains(values, Depth.STANDARD));
  }

  @Test
  void valuesShouldContainDeep() {
    // When
    Depth[] values = Depth.values();

    // Then
    assertTrue(contains(values, Depth.DEEP));
  }

  @Test
  void valueOfShouldReturnStandard() {
    // When
    Depth depth = Depth.valueOf("STANDARD");

    // Then
    assertEquals(Depth.STANDARD, depth);
  }

  @Test
  void valueOfShouldReturnDeep() {
    // When
    Depth depth = Depth.valueOf("DEEP");

    // Then
    assertEquals(Depth.DEEP, depth);
  }

  @Test
  void valueOfShouldThrowExceptionForInvalidValue() {
    // When & Then
    assertThrows(IllegalArgumentException.class, () -> Depth.valueOf("SHALLOW"));
  }

  @Test
  void valueOfShouldThrowExceptionForNullValue() {
    // When & Then
    assertThrows(NullPointerException.class, () -> Depth.valueOf(null));
  }

  @Test
  void valueOfShouldBeCaseSensitive() {
    // When & Then
    assertThrows(IllegalArgumentException.class, () -> Depth.valueOf("standard"));
    assertThrows(IllegalArgumentException.class, () -> Depth.valueOf("Standard"));
  }

  @Test
  void enumValuesShouldBeComparable() {
    // When
    int comparison = Depth.STANDARD.compareTo(Depth.DEEP);

    // Then
    assertTrue(comparison < 0); // STANDARD comes before DEEP
  }

  @Test
  void enumValuesShouldHaveCorrectOrdinal() {
    // Then
    assertEquals(0, Depth.STANDARD.ordinal());
    assertEquals(1, Depth.DEEP.ordinal());
  }

  @Test
  void enumValuesShouldBeEqualToThemselves() {
    // Then
    assertEquals(Depth.STANDARD, Depth.STANDARD);
    assertEquals(Depth.DEEP, Depth.DEEP);
  }

  @Test
  void enumValuesShouldNotBeEqualToEachOther() {
    // Then
    assertNotEquals(Depth.STANDARD, Depth.DEEP);
  }

  @Test
  void enumValuesShouldHaveConsistentHashCode() {
    // When
    int hashCode1 = Depth.STANDARD.hashCode();
    int hashCode2 = Depth.STANDARD.hashCode();

    // Then
    assertEquals(hashCode1, hashCode2);
  }

  @Test
  void enumValuesShouldHaveDifferentHashCodes() {
    // When
    int hashCode1 = Depth.STANDARD.hashCode();
    int hashCode2 = Depth.DEEP.hashCode();

    // Then
    assertNotEquals(hashCode1, hashCode2);
  }

  @Test
  void toStringShouldReturnEnumName() {
    // Then
    assertEquals("STANDARD", Depth.STANDARD.toString());
    assertEquals("DEEP", Depth.DEEP.toString());
  }

  @Test
  void enumCanBeUsedInSwitchStatement() {
    // Given
    Depth depth = Depth.STANDARD;

    // When
    String result =
        switch (depth) {
          case STANDARD -> "standard search";
          case DEEP -> "deep search";
        };

    // Then
    assertEquals("standard search", result);
  }

  @Test
  void valuesArrayShouldBeIndependent() {
    // Given
    Depth[] values1 = Depth.values();
    Depth[] values2 = Depth.values();

    // When
    values1[0] = null;

    // Then
    assertNull(values1[0]);
    assertNotNull(values2[0]);
  }

  private boolean contains(Depth[] values, Depth target) {
    for (Depth value : values) {
      if (value == target) {
        return true;
      }
    }
    return false;
  }
}
