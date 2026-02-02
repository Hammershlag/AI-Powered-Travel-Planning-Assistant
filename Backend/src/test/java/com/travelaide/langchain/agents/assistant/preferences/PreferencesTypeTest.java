package com.travelaide.langchain.agents.assistant.preferences;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.langchain.preferences.PreferenceType;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PreferenceTypeTest {

  @Test
  void shouldHaveAllExpectedValues() {
    // Given
    PreferenceType[] types = PreferenceType.values();

    // Then
    assertEquals(4, types.length, "Should have exactly 4 preference types");

    Set<String> typeNames = Arrays.stream(types).map(Enum::name).collect(Collectors.toSet());

    assertTrue(typeNames.contains("GENERAL"));
    assertTrue(typeNames.contains("TRANSPORTATION"));
    assertTrue(typeNames.contains("ACCOMMODATION"));
    assertTrue(typeNames.contains("ACTIVITIES"));
  }

  @Test
  void shouldConvertFromStringGeneral() {
    // When
    PreferenceType type = PreferenceType.valueOf("GENERAL");

    // Then
    assertEquals(PreferenceType.GENERAL, type);
  }

  @Test
  void shouldConvertFromStringTransportation() {
    // When
    PreferenceType type = PreferenceType.valueOf("TRANSPORTATION");

    // Then
    assertEquals(PreferenceType.TRANSPORTATION, type);
  }

  @Test
  void shouldConvertFromStringAccommodation() {
    // When
    PreferenceType type = PreferenceType.valueOf("ACCOMMODATION");

    // Then
    assertEquals(PreferenceType.ACCOMMODATION, type);
  }

  @Test
  void shouldConvertFromStringActivities() {
    // When
    PreferenceType type = PreferenceType.valueOf("ACTIVITIES");

    // Then
    assertEquals(PreferenceType.ACTIVITIES, type);
  }

  @Test
  void shouldThrowExceptionForInvalidValue() {
    // When & Then
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          PreferenceType.valueOf("INVALID");
        });
  }

  @Test
  void shouldThrowExceptionForNullValue() {
    // When & Then
    assertThrows(
        NullPointerException.class,
        () -> {
          PreferenceType.valueOf(null);
        });
  }

  @Test
  void shouldThrowExceptionForLowercaseValue() {
    // When & Then
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          PreferenceType.valueOf("general");
        });
  }

  @Test
  void shouldHaveConsistentOrdinalValues() {
    // Then
    assertEquals(0, PreferenceType.GENERAL.ordinal());
    assertEquals(1, PreferenceType.TRANSPORTATION.ordinal());
    assertEquals(2, PreferenceType.ACCOMMODATION.ordinal());
    assertEquals(3, PreferenceType.ACTIVITIES.ordinal());
  }

  @Test
  void shouldBeComparable() {
    // Then
    assertTrue(PreferenceType.GENERAL.compareTo(PreferenceType.TRANSPORTATION) < 0);
    assertTrue(PreferenceType.TRANSPORTATION.compareTo(PreferenceType.ACCOMMODATION) < 0);
    assertTrue(PreferenceType.ACCOMMODATION.compareTo(PreferenceType.ACTIVITIES) < 0);
    assertEquals(0, PreferenceType.GENERAL.compareTo(PreferenceType.GENERAL));
  }

  @Test
  void shouldReturnCorrectName() {
    // Then
    assertEquals("GENERAL", PreferenceType.GENERAL.name());
    assertEquals("TRANSPORTATION", PreferenceType.TRANSPORTATION.name());
    assertEquals("ACCOMMODATION", PreferenceType.ACCOMMODATION.name());
    assertEquals("ACTIVITIES", PreferenceType.ACTIVITIES.name());
  }

  @Test
  void shouldReturnCorrectToString() {
    // Then
    assertEquals("GENERAL", PreferenceType.GENERAL.toString());
    assertEquals("TRANSPORTATION", PreferenceType.TRANSPORTATION.toString());
    assertEquals("ACCOMMODATION", PreferenceType.ACCOMMODATION.toString());
    assertEquals("ACTIVITIES", PreferenceType.ACTIVITIES.toString());
  }

  @ParameterizedTest
  @EnumSource(PreferenceType.class)
  void shouldBeAbleToIterateAllValues(PreferenceType type) {
    // Then
    assertNotNull(type);
    assertNotNull(type.name());
    assertTrue(type.ordinal() >= 0 && type.ordinal() < 4);
  }

  @Test
  void shouldSupportEqualityComparison() {
    // Given
    PreferenceType type1 = PreferenceType.GENERAL;
    PreferenceType type2 = PreferenceType.GENERAL;
    PreferenceType type3 = PreferenceType.TRANSPORTATION;

    // Then
    assertEquals(type1, type2);
    assertNotEquals(type1, type3);
    assertSame(type1, type2); // Enums are singletons
  }

  @Test
  void shouldSupportSwitchStatements() {
    // Given
    PreferenceType type = PreferenceType.TRANSPORTATION;
    String result;

    // When
    switch (type) {
      case GENERAL:
        result = "general";
        break;
      case TRANSPORTATION:
        result = "transportation";
        break;
      case ACCOMMODATION:
        result = "accommodation";
        break;
      case ACTIVITIES:
        result = "activities";
        break;
      default:
        result = "unknown";
    }

    // Then
    assertEquals("transportation", result);
  }

  @Test
  void shouldBeUsableInHashBasedCollections() {
    // Given
    Set<PreferenceType> typeSet =
        Set.of(
            PreferenceType.GENERAL,
            PreferenceType.TRANSPORTATION,
            PreferenceType.ACCOMMODATION,
            PreferenceType.ACTIVITIES);

    // Then
    assertEquals(4, typeSet.size());
    assertTrue(typeSet.contains(PreferenceType.GENERAL));
    assertTrue(typeSet.contains(PreferenceType.TRANSPORTATION));
    assertTrue(typeSet.contains(PreferenceType.ACCOMMODATION));
    assertTrue(typeSet.contains(PreferenceType.ACTIVITIES));
  }

  @Test
  void shouldMaintainInsertionOrderInValuesArray() {
    // Given
    PreferenceType[] types = PreferenceType.values();

    // Then
    assertEquals(PreferenceType.GENERAL, types[0]);
    assertEquals(PreferenceType.TRANSPORTATION, types[1]);
    assertEquals(PreferenceType.ACCOMMODATION, types[2]);
    assertEquals(PreferenceType.ACTIVITIES, types[3]);
  }

  @Test
  void shouldHandleNullInEqualityCheck() {
    // Given
    PreferenceType type = PreferenceType.GENERAL;

    // Then
    assertNotEquals(null, type);
    assertNotEquals(type, null);
  }

  @Test
  void shouldNotEqualDifferentObjectType() {
    // Given
    PreferenceType type = PreferenceType.GENERAL;
    String notAnEnum = "GENERAL";

    // Then
    assertNotEquals(type, notAnEnum);
  }
}
