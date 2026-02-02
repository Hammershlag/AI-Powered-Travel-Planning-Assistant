package com.travelaide.langchain.graphs.negotiations;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NarratedDayItineraryTest {

  private ItineraryItem createItem(String id) {
    ItineraryItem item = new ItineraryItem();
    item.setId(id);
    return item;
  }

  @Test
  @DisplayName("Should pass when narrative contains no placeholders")
  void testNarrativeWithNoPlaceholders() {
    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Just a relaxing day at the beach.")
            .items(new ArrayList<>())
            .build();

    assertTrue(
        day.isNarrativeConsistent(), "Narrative without placeholders should always be valid");
  }

  @Test
  @DisplayName("Should pass when single placeholder exists in items list")
  void testSinglePlaceholderExists() {
    // Given
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("hotel_1"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Check in at {{hotel_1}}.")
            .items(items)
            .build();

    // Then
    assertTrue(day.isNarrativeConsistent());
  }

  @Test
  @DisplayName("Should pass when multiple placeholders all exist")
  void testMultiplePlaceholdersExist() {
    // Given
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("flight_a"));
    items.add(createItem("hotel_b"));
    items.add(createItem("rest_c"));

    String narrative = "Fly in with {{flight_a}}, stay at {{hotel_b}}, and eat at {{rest_c}}.";

    NarratedDayItinerary day =
        NarratedDayItinerary.builder().dayNumber(1).narrative(narrative).items(items).build();

    // Then
    assertTrue(day.isNarrativeConsistent());
  }

  @Test
  @DisplayName("Should handle placeholders with whitespace trimming")
  void testPlaceholderWhitespaceTrimming() {
    // The regex logic `matcher.group(1).trim()` allows {{  id  }} to match "id"
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("transport_123"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Take {{  transport_123 }} to the city.")
            .items(items)
            .build();

    assertTrue(day.isNarrativeConsistent(), "Should trim whitespace inside braces");
  }

  @Test
  @DisplayName("Should fail when a placeholder is missing from the list")
  void testMissingKey() {
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("hotel_1"));

    // Narrative references 'flight_1' which is NOT in the list
    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Arrive via {{flight_1}} and go to {{hotel_1}}.")
            .items(items)
            .build();

    assertFalse(day.isNarrativeConsistent(), "Should fail because flight_1 is missing");
  }

  @Test
  @DisplayName("Should fail when list is null but narrative has placeholders")
  void testNullListWithPlaceholders() {
    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Go to {{hotel_1}}.")
            .items(null) // List is null
            .build();

    assertFalse(day.isNarrativeConsistent());
  }

  @Test
  @DisplayName("Should fail when there is a typo in the placeholder ID")
  void testTypoInKey() {
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("restaurant_greek"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            // Typo: 'restaurant_greeek' (extra 'e')
            .narrative("Dinner at {{restaurant_greeek}}.")
            .items(items)
            .build();

    assertFalse(day.isNarrativeConsistent());
  }

  @Test
  @DisplayName("Should return true (or ignore) if narrative is null")
  void testNullNarrative() {
    // If narrative is null, there are no placeholders to fail on.
    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative(null)
            .items(new ArrayList<>())
            .build();

    assertTrue(day.isNarrativeConsistent());
  }

  @Test
  @DisplayName("Should fail when narrative has single braces like {id}")
  void testSingleBraces() {
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("id"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Go to {id}.") // Invalid: missing double braces
            .items(items)
            .build();

    assertFalse(day.isNarrativeConsistent(), "Should fail for single braces { }");
  }

  @Test
  @DisplayName("Should fail when narrative has unbalanced braces like {{id}")
  void testUnbalancedBracesLeft() {
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("id"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Go to {{id.") // Invalid: missing closing braces
            .items(items)
            .build();

    assertFalse(day.isNarrativeConsistent());
  }

  @Test
  @DisplayName("Should fail when narrative has unbalanced braces like {id}}")
  void testUnbalancedBracesRight() {
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("id"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Go to {id}}.") // Invalid: missing one opening brace
            .items(items)
            .build();

    assertFalse(day.isNarrativeConsistent());
  }

  @Test
  @DisplayName("Should fail when narrative has triple braces {{{id}}}")
  void testTripleBraces() {
    // This is ambiguous and should be rejected to ensure clean frontend parsing
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("id"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Go to {{{id}}}.")
            .items(items)
            .build();

    assertFalse(day.isNarrativeConsistent(), "Should fail for triple braces");
  }

  @Test
  @DisplayName("Should pass when narrative has valid placeholders surrounded by text")
  void testValidComplexNarrative() {
    List<ItineraryItem> items = new ArrayList<>();
    items.add(createItem("a"));
    items.add(createItem("b"));

    NarratedDayItinerary day =
        NarratedDayItinerary.builder()
            .dayNumber(1)
            .narrative("Start: {{a}}. End: {{b}}.")
            .items(items)
            .build();

    assertTrue(day.isNarrativeConsistent());
  }
}
