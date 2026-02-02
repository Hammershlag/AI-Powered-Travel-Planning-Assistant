package com.travelaide.api.serpapi.hotels;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.utils.GpsCoordinates;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class HotelsModelsTest {

  @Test
  void cleanedHotel_shouldSetAndGetAllProperties() {
    // Given
    GpsCoordinates coords = new GpsCoordinates(40.7128, -74.0060);
    CleanedHotel hotel = new CleanedHotel();

    // When
    hotel.setName("Grand Hotel");
    hotel.setUrl("https://example.com/grand");
    hotel.setRatePerNight("$150");
    hotel.setTotalRate("$450");
    hotel.setRating("4.5");
    hotel.setCheckInTime("3:00 PM");
    hotel.setCheckOutTime("11:00 AM");
    hotel.setGpsCoordinates(coords);

    // Then
    assertEquals("Grand Hotel", hotel.getName());
    assertEquals("https://example.com/grand", hotel.getUrl());
    assertEquals("$150", hotel.getRatePerNight());
    assertEquals("$450", hotel.getTotalRate());
    assertEquals("4.5", hotel.getRating());
    assertEquals("3:00 PM", hotel.getCheckInTime());
    assertEquals("11:00 AM", hotel.getCheckOutTime());
    assertEquals(coords, hotel.getGpsCoordinates());
  }

  @Test
  void cleanedHotel_toString_shouldContainAllFields() {
    // Given
    CleanedHotel hotel =
        new CleanedHotel(
            "Test Hotel",
            "https://test.com",
            "$100",
            "$300",
            "4.0",
            "2:00 PM",
            "10:00 AM",
            new GpsCoordinates(51.5074, -0.1278));

    // When
    String result = hotel.toString();

    // Then
    assertTrue(result.contains("Test Hotel"));
    assertTrue(result.contains("https://test.com"));
    assertTrue(result.contains("$100"));
    assertTrue(result.contains("$300"));
    assertTrue(result.contains("4.0"));
    assertTrue(result.contains("2:00 PM"));
    assertTrue(result.contains("10:00 AM"));
  }

  @Test
  void hotelProperty_shouldSetAndGetAllProperties() {
    // Given
    HotelProperty property = new HotelProperty();
    Rate ratePerNight = new Rate("$200");
    Rate totalRate = new Rate("$600");
    GpsCoordinates coords = new GpsCoordinates(48.8566, 2.3522);

    // When
    property.setName("Paris Hotel");
    property.setLink("https://example.com/paris");
    property.setRatePerNight(ratePerNight);
    property.setTotalRate(totalRate);
    property.setRating("4.7");
    property.setCheckInTime("4:00 PM");
    property.setCheckOutTime("12:00 PM");
    property.setGpsCoordinates(coords);

    // Then
    assertEquals("Paris Hotel", property.getName());
    assertEquals("https://example.com/paris", property.getLink());
    assertEquals("$200", property.getRatePerNight().getLowest());
    assertEquals("$600", property.getTotalRate().getLowest());
    assertEquals("4.7", property.getRating());
    assertEquals("4:00 PM", property.getCheckInTime());
    assertEquals("12:00 PM", property.getCheckOutTime());
    assertEquals(coords, property.getGpsCoordinates());
  }

  @Test
  void rate_shouldSetAndGetLowest() {
    // Given, When
    Rate rate = new Rate("$125");

    // Then
    assertEquals("$125", rate.getLowest());
  }

  @Test
  void rate_shouldHandleNullValue() {
    // Given, When
    Rate rate = new Rate();
    rate.setLowest(null);

    // Then
    assertNull(rate.getLowest());
  }

  @Test
  void hotelSearchParams_shouldUseDefaultValues() {
    // Given, When
    HotelSearchParams params = new HotelSearchParams("Tokyo", "2024-12-01", "2024-12-05");

    // Then
    assertEquals("Tokyo", params.getQuery());
    assertEquals("2024-12-01", params.getCheckInDate());
    assertEquals("2024-12-05", params.getCheckOutDate());
    assertEquals(1, params.getAdults());
    assertEquals(false, params.getVacationRentals());
    assertEquals(Currency.getInstance("USD"), params.getCurrency());
    assertEquals(Locale.ENGLISH.getLanguage(), params.getHl());
    assertEquals(Locale.US.getCountry().toLowerCase(), params.getGl());
  }

  @Test
  void hotelSearchParams_shouldAllowCustomValues() {
    // Given, When
    HotelSearchParams params = new HotelSearchParams();
    params.setQuery("Berlin");
    params.setCheckInDate("2025-06-10");
    params.setCheckOutDate("2025-06-15");
    params.setAdults(3);
    params.setVacationRentals(true);
    params.setCurrency(Currency.getInstance("EUR"));
    params.setHl(Locale.GERMAN.getLanguage());
    params.setGl(Locale.GERMANY.getCountry().toLowerCase());

    // Then
    assertEquals("Berlin", params.getQuery());
    assertEquals("2025-06-10", params.getCheckInDate());
    assertEquals("2025-06-15", params.getCheckOutDate());
    assertEquals(3, params.getAdults());
    assertEquals(true, params.getVacationRentals());
    assertEquals(Currency.getInstance("EUR"), params.getCurrency());
    assertEquals(Locale.GERMAN.getLanguage(), params.getHl());
    assertEquals(Locale.GERMANY.getCountry().toLowerCase(), params.getGl());
  }

  @Test
  void hotelSearchResponse_shouldHandleEmptyProperties() {
    // Given, When
    HotelSearchResponse response = new HotelSearchResponse();

    // Then
    assertNull(response.getProperties());
  }

  @Test
  void hotelSearchResponse_shouldStorePropertiesList() {
    // Given
    HotelProperty property1 = new HotelProperty();
    property1.setName("Hotel A");

    HotelProperty property2 = new HotelProperty();
    property2.setName("Hotel B");

    HotelSearchResponse response = new HotelSearchResponse();

    // When
    response.setProperties(List.of(property1, property2));

    // Then
    assertNotNull(response.getProperties());
    assertEquals(2, response.getProperties().size());
    assertEquals("Hotel A", response.getProperties().get(0).getName());
    assertEquals("Hotel B", response.getProperties().get(1).getName());
  }

  @Test
  void cleanedHotel_shouldHandleNullValues() {
    // Given, When
    CleanedHotel hotel = new CleanedHotel();

    // Then
    assertNull(hotel.getName());
    assertNull(hotel.getUrl());
    assertNull(hotel.getRatePerNight());
    assertNull(hotel.getTotalRate());
    assertNull(hotel.getRating());
    assertNull(hotel.getCheckInTime());
    assertNull(hotel.getCheckOutTime());
    assertNull(hotel.getGpsCoordinates());
  }

  @Test
  void hotelProperty_shouldHandlePartialData() {
    // Given, When
    HotelProperty property = new HotelProperty();
    property.setName("Minimal Hotel");
    property.setLink("https://minimal.com");

    // Then
    assertEquals("Minimal Hotel", property.getName());
    assertEquals("https://minimal.com", property.getLink());
    assertNull(property.getRatePerNight());
    assertNull(property.getTotalRate());
    assertNull(property.getRating());
  }
}
