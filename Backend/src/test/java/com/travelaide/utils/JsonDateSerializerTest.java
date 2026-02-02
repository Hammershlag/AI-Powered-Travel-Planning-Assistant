package com.travelaide.utils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.travelaide.utils.serialization.JsonDateSerializer;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("JsonDateSerializer Tests")
class JsonDateSerializerTest {

  private JsonDateSerializer serializer;

  @Mock private JsonGenerator jsonGenerator;

  @Mock private SerializerProvider serializerProvider;

  @BeforeEach
  void setUp() {
    serializer = new JsonDateSerializer();
  }

  @Test
  @DisplayName("Should serialize LocalDateTime to formatted string")
  void testSerialize_Valid() throws IOException {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 11, 29, 15, 30, 45);
    ArgumentCaptor<String> stringCaptor = ArgumentCaptor.forClass(String.class);

    serializer.serialize(localDateTime, jsonGenerator, serializerProvider);

    verify(jsonGenerator).writeString(stringCaptor.capture());
    String result = stringCaptor.getValue();

    assertNotNull(result);
    assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\+\\d{4}"));
    assertTrue(result.startsWith("2024-11-29T15:30:45"));
  }

  @Test
  @DisplayName("Should serialize midnight correctly")
  void testSerialize_Midnight() throws IOException {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 1, 1, 0, 0, 0);
    ArgumentCaptor<String> stringCaptor = ArgumentCaptor.forClass(String.class);

    serializer.serialize(localDateTime, jsonGenerator, serializerProvider);

    verify(jsonGenerator).writeString(stringCaptor.capture());
    String result = stringCaptor.getValue();

    assertTrue(result.startsWith("2024-01-01T00:00:00"));
  }

  @Test
  @DisplayName("Should serialize with timezone offset")
  void testSerialize_WithTimezone() throws IOException {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 6, 15, 12, 30, 0);
    ZonedDateTime zonedDateTime = ZonedDateTime.of(localDateTime, ZoneId.systemDefault());
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.Z");
    String expected = zonedDateTime.format(formatter);

    ArgumentCaptor<String> stringCaptor = ArgumentCaptor.forClass(String.class);

    serializer.serialize(localDateTime, jsonGenerator, serializerProvider);

    verify(jsonGenerator).writeString(stringCaptor.capture());
    assertEquals(expected, stringCaptor.getValue());
  }

  @Test
  @DisplayName("Should serialize end of year correctly")
  void testSerialize_EndOfYear() throws IOException {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 12, 31, 23, 59, 59);
    ArgumentCaptor<String> stringCaptor = ArgumentCaptor.forClass(String.class);

    serializer.serialize(localDateTime, jsonGenerator, serializerProvider);

    verify(jsonGenerator).writeString(stringCaptor.capture());
    String result = stringCaptor.getValue();

    assertTrue(result.startsWith("2024-12-31T23:59:59"));
  }

  @Test
  @DisplayName("Should call writeString exactly once")
  void testSerialize_CallsWriteStringOnce() throws IOException {
    LocalDateTime localDateTime = LocalDateTime.of(2024, 6, 15, 10, 30, 0);

    serializer.serialize(localDateTime, jsonGenerator, serializerProvider);

    verify(jsonGenerator, times(1)).writeString(anyString());
  }
}
