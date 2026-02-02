package com.travelaide.api.serpapi.hotels;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import dev.langchain4j.agent.tool.ToolSpecification;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

@ExtendWith(MockitoExtension.class)
class SerpApiHotelToolTest {

  @Mock private SerpApiHotelClient client;

  private SerpApiHotelTool tool;
  private ListAppender<ILoggingEvent> logAppender;
  private Logger logger;

  private final String conversationId = "conversationId";

  @BeforeEach
  void setUp() {
    tool = new SerpApiHotelTool(client);

    logger = (Logger) LoggerFactory.getLogger(SerpApiHotelTool.class);
    logAppender = new ListAppender<>();
    logAppender.start();
    logger.addAppender(logAppender);
  }

  @AfterEach
  void tearDown() {
    logger.detachAppender(logAppender);
  }

  @Test
  void toSpecification_shouldReturnValidToolSpecification() {
    // When
    ToolSpecification spec = tool.toSpecification();

    // Then
    assertNotNull(spec);
    assertEquals("serpApiHotelSearch", spec.name());
    assertEquals("Search hotels using SerpAPI Google Hotels engine", spec.description());
    assertNotNull(spec.parameters());
  }

  @Test
  void execute_shouldReturnHotels_whenClientReturnsData() {
    // Given
    HotelSearchParams params = new HotelSearchParams("London", "2024-12-15", "2024-12-18");
    params.setAdults(2);

    List<CleanedHotel> expectedHotels = createMockHotels();
    when(client.getCleanHotels(any(HotelSearchParams.class))).thenReturn(expectedHotels);

    // When
    List<CleanedHotel> result = tool.execute(params, conversationId);

    // Then
    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals("Luxury Hotel", result.get(0).getName());
    assertEquals("Budget Inn", result.get(1).getName());
    verify(client, times(1)).getCleanHotels(params);
  }

  @Test
  void execute_shouldReturnEmptyList_whenClientReturnsEmpty() {
    // Given
    HotelSearchParams params = new HotelSearchParams("Unknown Place", "2024-12-01", "2024-12-02");

    when(client.getCleanHotels(any(HotelSearchParams.class))).thenReturn(new ArrayList<>());

    // When
    List<CleanedHotel> result = tool.execute(params, conversationId);

    // Then

    assertNotNull(result);
    assertTrue(result.isEmpty());
    verify(client, times(1)).getCleanHotels(params);
  }

  @Test
  void execute_shouldThrowRuntimeException_whenClientThrowsException() {
    // Given
    HotelSearchParams params = new HotelSearchParams("Test City", "2024-12-10", "2024-12-12");

    when(client.getCleanHotels(any(HotelSearchParams.class)))
        .thenThrow(new RuntimeException("API Error"));

    // When & Then
    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> tool.execute(params, conversationId));
    assertTrue(exception.getMessage().contains("Failed to search hotels"));
    assertTrue(exception.getMessage().contains("API Error"));
    assertNotNull(exception.getCause());
    verify(client, times(1)).getCleanHotels(params);
  }

  @Test
  void execute_shouldHandleAllParameters() {
    // Given
    HotelSearchParams params = new HotelSearchParams();
    params.setQuery("Barcelona");
    params.setCheckInDate("2025-01-10");
    params.setCheckOutDate("2025-01-15");
    params.setAdults(4);
    params.setVacationRentals(true);

    when(client.getCleanHotels(any(HotelSearchParams.class))).thenReturn(createMockHotels());

    // When
    List<CleanedHotel> result = tool.execute(params, conversationId);

    // Then

    assertNotNull(result);
    verify(client, times(1)).getCleanHotels(params);
  }

  @Test
  void execute_shouldLogInfoWithCorrectParameters() {
    // Given
    HotelSearchParams params = new HotelSearchParams("Miami", "2024-12-20", "2024-12-25");
    params.setAdults(3);

    when(client.getCleanHotels(any(HotelSearchParams.class))).thenReturn(createMockHotels());

    // When
    tool.execute(params, conversationId);

    // Then

    List<ILoggingEvent> logEvents = logAppender.list;
    assertTrue(
        logEvents.stream()
            .anyMatch(
                event ->
                    event.getLevel() == Level.INFO
                        && event.getFormattedMessage().contains("Executing hotel search")
                        && event.getFormattedMessage().contains("Miami")
                        && event.getFormattedMessage().contains("2024-12-20")
                        && event.getFormattedMessage().contains("2024-12-25")
                        && event.getFormattedMessage().contains("3")));
    verify(client, times(1)).getCleanHotels(params);
  }

  @Test
  void execute_shouldLogError_whenExceptionOccurs() {
    // Given
    HotelSearchParams params = new HotelSearchParams("Test City", "2024-12-10", "2024-12-12");

    RuntimeException testException = new RuntimeException("Test API failure");
    when(client.getCleanHotels(any(HotelSearchParams.class))).thenThrow(testException);

    // When & Then
    assertThrows(RuntimeException.class, () -> tool.execute(params, conversationId));

    // Verify error logging
    List<ILoggingEvent> logEvents = logAppender.list;
    assertTrue(
        logEvents.stream()
            .anyMatch(
                event ->
                    event.getLevel() == Level.ERROR
                        && event.getFormattedMessage().contains("Error during hotel search")));
  }

  @Test
  void execute_shouldPreserveOriginalException() {
    // Given
    HotelSearchParams params = new HotelSearchParams("Test", "2024-12-01", "2024-12-02");

    IllegalStateException originalException = new IllegalStateException("Original error");
    when(client.getCleanHotels(any(HotelSearchParams.class))).thenThrow(originalException);

    // When & Then
    RuntimeException thrown =
        assertThrows(RuntimeException.class, () -> tool.execute(params, conversationId));

    assertEquals(originalException, thrown.getCause());
    assertTrue(thrown.getMessage().contains("Original error"));
  }

  @Test
  void execute_shouldHandleNullCheckInCheckOut() {
    // Given - testing with nulls in params (should be caught by validation elsewhere)
    HotelSearchParams params = new HotelSearchParams();
    params.setQuery("Test City");
    params.setCheckInDate(null);
    params.setCheckOutDate(null);
    params.setAdults(1);

    when(client.getCleanHotels(any(HotelSearchParams.class))).thenReturn(new ArrayList<>());

    // When
    List<CleanedHotel> result = tool.execute(params, conversationId);

    // Then
    assertNotNull(result);
    verify(client, times(1)).getCleanHotels(params);
  }

  @Test
  void constructor_shouldAcceptClient() {
    // When & Then - verifying Lombok @RequiredArgsConstructor works
    assertDoesNotThrow(() -> new SerpApiHotelTool(client));

    SerpApiHotelTool newTool = new SerpApiHotelTool(client);
    assertNotNull(newTool);
  }

  private List<CleanedHotel> createMockHotels() {
    List<CleanedHotel> hotels = new ArrayList<>();

    CleanedHotel hotel1 = new CleanedHotel();
    hotel1.setName("Luxury Hotel");
    hotel1.setUrl("https://example.com/luxury");
    hotel1.setRatePerNight("$250");
    hotel1.setTotalRate("$750");
    hotel1.setRating("4.8");
    hotel1.setCheckInTime("3:00 PM");
    hotel1.setCheckOutTime("11:00 AM");

    CleanedHotel hotel2 = new CleanedHotel();
    hotel2.setName("Budget Inn");
    hotel2.setUrl("https://example.com/budget");
    hotel2.setRatePerNight("$80");
    hotel2.setTotalRate("$240");
    hotel2.setRating("4.2");
    hotel2.setCheckInTime("2:00 PM");
    hotel2.setCheckOutTime("10:00 AM");

    hotels.add(hotel1);
    hotels.add(hotel2);

    return hotels;
  }
}
