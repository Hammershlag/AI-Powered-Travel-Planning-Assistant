package com.travelaide.utils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("DateConverter Tests")
class DateConverterTest {

  @Mock private Clock clock;

  private DateConverter dateConverter;

  private static final ZoneId TEST_ZONE = ZoneId.of("Europe/Warsaw");
  private static final ZoneId UTC_ZONE = ZoneId.of("UTC");

  @BeforeEach
  void setUp() {
    lenient().when(clock.getZone()).thenReturn(TEST_ZONE);
    dateConverter = new DateConverter(clock);
  }

  @Test
  @DisplayName("Should convert LocalDateTime to Date")
  void testToDate_Valid() {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 11, 29, 15, 30, 45);

    Date result = dateConverter.toDate(localDateTime);

    assertNotNull(result);
    // Verify the conversion is correct by converting back
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), TEST_ZONE);
    assertEquals(localDateTime, converted);
  }

  @Test
  @DisplayName("Should return null when converting null LocalDateTime to Date")
  void testToDate_Null() {
    Date result = dateConverter.toDate(null);

    assertNull(result);
  }

  @Test
  @DisplayName("Should convert Date to LocalDateTime")
  void testToLocalDateTime_Valid() {
    Date date = new Date();

    LocalDateTime result = dateConverter.toLocalDateTime(date);

    assertNotNull(result);
    // Verify the conversion is correct by converting back
    Date converted = Date.from(result.atZone(TEST_ZONE).toInstant());
    assertEquals(date.getTime(), converted.getTime());
  }

  @Test
  @DisplayName("Should return null when converting null Date to LocalDateTime")
  void testToLocalDateTime_Null() {
    LocalDateTime result = dateConverter.toLocalDateTime(null);

    assertNull(result);
  }

  @Test
  @DisplayName("Should convert midnight LocalDateTime correctly")
  void testToDate_Midnight() {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 1, 1, 0, 0, 0);

    Date result = dateConverter.toDate(localDateTime);

    assertNotNull(result);
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), TEST_ZONE);
    assertEquals(localDateTime, converted);
  }

  @Test
  @DisplayName("Should convert end of day LocalDateTime correctly")
  void testToDate_EndOfDay() {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 12, 31, 23, 59, 59);

    Date result = dateConverter.toDate(localDateTime);

    assertNotNull(result);
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), TEST_ZONE);
    assertEquals(localDateTime, converted);
  }

  @Test
  @DisplayName("Should handle round-trip conversion LocalDateTime -> Date -> LocalDateTime")
  void testRoundTrip_LocalDateTimeToDateToLocalDateTime() {
    LocalDateTime original = LocalDateTime.of(2024, 6, 15, 10, 30, 45, 123456789);

    Date date = dateConverter.toDate(original);
    LocalDateTime result = dateConverter.toLocalDateTime(date);

    assertEquals(
        original.truncatedTo(java.time.temporal.ChronoUnit.MILLIS),
        result.truncatedTo(java.time.temporal.ChronoUnit.MILLIS));
  }

  @Test
  @DisplayName("Should handle round-trip conversion Date -> LocalDateTime -> Date")
  void testRoundTrip_DateToLocalDateTimeToDate() {
    Date original = new Date();

    LocalDateTime localDateTime = dateConverter.toLocalDateTime(original);
    Date result = dateConverter.toDate(localDateTime);

    assertEquals(original.getTime(), result.getTime());
  }

  @Test
  @DisplayName("Should respect timezone when converting")
  void testToDate_WithDifferentTimezone() {
    when(clock.getZone()).thenReturn(UTC_ZONE);
    dateConverter = new DateConverter(clock);

    LocalDateTime localDateTime = LocalDateTime.of(2024, 6, 15, 12, 0, 0);

    Date result = dateConverter.toDate(localDateTime);

    assertNotNull(result);
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), UTC_ZONE);
    assertEquals(localDateTime, converted);
  }

  @Test
  @DisplayName("Should respect timezone when converting Date to LocalDateTime")
  void testToLocalDateTime_WithDifferentTimezone() {
    when(clock.getZone()).thenReturn(UTC_ZONE);
    dateConverter = new DateConverter(clock);

    Instant instant = Instant.parse("2024-06-15T12:00:00Z");
    Date date = Date.from(instant);

    LocalDateTime result = dateConverter.toLocalDateTime(date);

    assertNotNull(result);
    assertEquals(LocalDateTime.of(2024, 6, 15, 12, 0, 0), result);
  }

  @Test
  @DisplayName("Should handle leap year date correctly")
  void testToDate_LeapYear() {
    LocalDateTime leapDay = LocalDateTime.of(2024, 2, 29, 10, 30, 0);

    Date result = dateConverter.toDate(leapDay);

    assertNotNull(result);
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), TEST_ZONE);
    assertEquals(leapDay, converted);
  }

  @Test
  @DisplayName("Should handle DST transition correctly")
  void testToDate_DSTTransition() {
    LocalDateTime beforeDST = LocalDateTime.of(2024, 3, 31, 1, 30, 0);

    Date result = dateConverter.toDate(beforeDST);

    assertNotNull(result);
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), TEST_ZONE);
    assertEquals(beforeDST, converted);
  }

  @Test
  @DisplayName("Should convert very old date correctly")
  void testToDate_HistoricalDate() {
    LocalDateTime historical = LocalDateTime.of(1970, 1, 1, 0, 0, 0);

    Date result = dateConverter.toDate(historical);

    assertNotNull(result);
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), TEST_ZONE);
    assertEquals(historical, converted);
  }

  @Test
  @DisplayName("Should convert future date correctly")
  void testToDate_FutureDate() {
    LocalDateTime future = LocalDateTime.of(2050, 12, 31, 23, 59, 59);

    Date result = dateConverter.toDate(future);

    assertNotNull(result);
    LocalDateTime converted = LocalDateTime.ofInstant(result.toInstant(), TEST_ZONE);
    assertEquals(future, converted);
  }

  @Test
  @DisplayName("Should use clock's zone consistently")
  void testClockZoneUsage() {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 6, 15, 12, 0, 0);
    Date date = new Date();

    dateConverter.toDate(localDateTime);
    dateConverter.toLocalDateTime(date);

    verify(clock, atLeast(2)).getZone();
  }
}
