package com.travelaide.api.serpapi.hotels;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.utils.GpsCoordinates;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SerpApiHotelClientCleanDataTest {

  private SerpApiHotelClient client;

  @BeforeEach
  void setUp() {
    client = new SerpApiHotelClient("test-api-key");
  }

  @Nested
  @DisplayName("Filtering Tests")
  class FilteringTests {

    @Test
    @DisplayName("Should filter out properties with null link")
    void shouldFilterOutPropertiesWithNullLink() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Hotel Without Link");
      property.setLink(null);
      property.setRatePerNight(new Rate("$100"));
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertTrue(result.isEmpty(), "Properties with null link should be filtered out");
    }

    @Test
    @DisplayName("Should filter out properties with empty link")
    void shouldFilterOutPropertiesWithEmptyLink() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Hotel With Empty Link");
      property.setLink("");
      property.setRatePerNight(new Rate("$100"));
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertTrue(result.isEmpty(), "Properties with empty link should be filtered out");
    }

    @Test
    @DisplayName("Should filter out properties with no rates")
    void shouldFilterOutPropertiesWithNoRates() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Hotel Without Rates");
      property.setLink("https://example.com/hotel");
      property.setRatePerNight(null);
      property.setTotalRate(null);
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertTrue(result.isEmpty(), "Properties without any rates should be filtered out");
    }

    @Test
    @DisplayName("Should include property with only ratePerNight")
    void shouldIncludePropertyWithOnlyRatePerNight() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Budget Hotel");
      property.setLink("https://example.com/budget");
      property.setRatePerNight(new Rate("$75"));
      property.setTotalRate(null);
      property.setRating("4.0");
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      CleanedHotel hotel = result.get(0);
      assertEquals("Budget Hotel", hotel.getName());
      assertEquals("$75", hotel.getRatePerNight());
      assertNull(hotel.getTotalRate());
    }

    @Test
    @DisplayName("Should include property with only totalRate")
    void shouldIncludePropertyWithOnlyTotalRate() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Luxury Hotel");
      property.setLink("https://example.com/luxury");
      property.setRatePerNight(null);
      property.setTotalRate(new Rate("$500"));
      property.setRating("4.8");
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      CleanedHotel hotel = result.get(0);
      assertEquals("Luxury Hotel", hotel.getName());
      assertNull(hotel.getRatePerNight());
      assertEquals("$500", hotel.getTotalRate());
    }
  }

  @Nested
  @DisplayName("Data Mapping Tests")
  class DataMappingTests {

    @Test
    @DisplayName("Should correctly map all hotel fields")
    void shouldCorrectlyMapAllHotelFields() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Complete Hotel");
      property.setLink("https://example.com/complete");
      property.setRatePerNight(new Rate("$120"));
      property.setTotalRate(new Rate("$360"));
      property.setRating("4.5");
      property.setCheckInTime("3:00 PM");
      property.setCheckOutTime("11:00 AM");

      GpsCoordinates coordinates = new GpsCoordinates();
      coordinates.setLatitude(40.7128);
      coordinates.setLongitude(-74.0060);
      property.setGpsCoordinates(coordinates);

      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      CleanedHotel hotel = result.get(0);
      assertEquals("Complete Hotel", hotel.getName());
      assertEquals("https://example.com/complete", hotel.getUrl());
      assertEquals("$120", hotel.getRatePerNight());
      assertEquals("$360", hotel.getTotalRate());
      assertEquals("4.5", hotel.getRating());
      assertEquals("3:00 PM", hotel.getCheckInTime());
      assertEquals("11:00 AM", hotel.getCheckOutTime());
      assertNotNull(hotel.getGpsCoordinates());
      assertEquals(40.7128, hotel.getGpsCoordinates().getLatitude());
      assertEquals(-74.0060, hotel.getGpsCoordinates().getLongitude());
    }

    @Test
    @DisplayName("Should set rating to N/A when rating is null")
    void shouldSetRatingToNAWhenRatingIsNull() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("New Hotel");
      property.setLink("https://example.com/new");
      property.setRatePerNight(new Rate("$200"));
      property.setRating(null);
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      assertEquals("N/A", result.get(0).getRating());
    }

    @Test
    @DisplayName("Should preserve rating when it is provided")
    void shouldPreserveRatingWhenProvided() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Rated Hotel");
      property.setLink("https://example.com/rated");
      property.setRatePerNight(new Rate("$150"));
      property.setRating("4.7");
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      assertEquals("4.7", result.get(0).getRating());
    }

    @Test
    @DisplayName("Should handle null optional fields gracefully")
    void shouldHandleNullOptionalFieldsGracefully() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Minimal Hotel");
      property.setLink("https://example.com/minimal");
      property.setRatePerNight(new Rate("$90"));
      property.setCheckInTime(null);
      property.setCheckOutTime(null);
      property.setGpsCoordinates(null);
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      CleanedHotel hotel = result.get(0);
      assertNull(hotel.getCheckInTime());
      assertNull(hotel.getCheckOutTime());
      assertNull(hotel.getGpsCoordinates());
    }
  }

  @Nested
  @DisplayName("Edge Cases Tests")
  class EdgeCasesTests {

    @Test
    @DisplayName("Should return empty list when response has null properties")
    void shouldReturnEmptyListWhenResponseHasNullProperties() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      response.setProperties(null);

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertNotNull(result);
      assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list when properties list is empty")
    void shouldReturnEmptyListWhenPropertiesListIsEmpty() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      response.setProperties(new ArrayList<>());

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertNotNull(result);
      assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should handle mixed valid and invalid properties")
    void shouldHandleMixedValidAndInvalidProperties() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();

      // Valid property
      HotelProperty validProperty = new HotelProperty();
      validProperty.setName("Valid Hotel");
      validProperty.setLink("https://example.com/valid");
      validProperty.setRatePerNight(new Rate("$100"));

      // Invalid property - no link
      HotelProperty noLinkProperty = new HotelProperty();
      noLinkProperty.setName("No Link Hotel");
      noLinkProperty.setRatePerNight(new Rate("$80"));

      // Invalid property - no rates
      HotelProperty noRatesProperty = new HotelProperty();
      noRatesProperty.setName("No Rates Hotel");
      noRatesProperty.setLink("https://example.com/norates");

      // Another valid property
      HotelProperty validProperty2 = new HotelProperty();
      validProperty2.setName("Valid Hotel 2");
      validProperty2.setLink("https://example.com/valid2");
      validProperty2.setTotalRate(new Rate("$300"));

      response.setProperties(
          List.of(validProperty, noLinkProperty, noRatesProperty, validProperty2));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(2, result.size());
      assertEquals("Valid Hotel", result.get(0).getName());
      assertEquals("Valid Hotel 2", result.get(1).getName());
    }

    @Test
    @DisplayName("Should handle both rates present")
    void shouldHandleBothRatesPresent() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Full Rates Hotel");
      property.setLink("https://example.com/fullrates");
      property.setRatePerNight(new Rate("$150"));
      property.setTotalRate(new Rate("$450"));
      property.setRating("4.6");
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      CleanedHotel hotel = result.get(0);
      assertEquals("$150", hotel.getRatePerNight());
      assertEquals("$450", hotel.getTotalRate());
    }

    @Test
    @DisplayName("Should handle special characters in hotel names and URLs")
    void shouldHandleSpecialCharactersInHotelNamesAndUrls() throws Exception {
      // Given
      HotelSearchResponse response = new HotelSearchResponse();
      HotelProperty property = new HotelProperty();
      property.setName("Hôtel Café & Restaurant");
      property.setLink("https://example.com/hotel?id=123&ref=search");
      property.setRatePerNight(new Rate("€120"));
      property.setRating("4.9");
      response.setProperties(List.of(property));

      // When
      List<CleanedHotel> result = invokeCleanHotelData(response);

      // Then
      assertEquals(1, result.size());
      CleanedHotel hotel = result.get(0);
      assertEquals("Hôtel Café & Restaurant", hotel.getName());
      assertEquals("https://example.com/hotel?id=123&ref=search", hotel.getUrl());
      assertEquals("€120", hotel.getRatePerNight());
    }
  }

  // Helper method to invoke private cleanHotelData method using reflection
  private List<CleanedHotel> invokeCleanHotelData(HotelSearchResponse response) throws Exception {
    Method method =
        SerpApiHotelClient.class.getDeclaredMethod("cleanHotelData", HotelSearchResponse.class);
    method.setAccessible(true);
    return (List<CleanedHotel>) method.invoke(client, response);
  }
}
