package com.travelaide.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.node.TextNode;
import com.travelaide.utils.serialization.JsonDateDeserializer;
import com.travelaide.utils.serialization.JsonDateSerializer;
import java.io.IOException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("JsonDateDeserializer Tests")
class JsonDateDeserializerTest {

  private JsonDateDeserializer deserializer;

  @Mock private JsonParser jsonParser;

  @Mock private DeserializationContext deserializationContext;

  @Mock private ObjectCodec objectCodec;

  @BeforeEach
  void setUp() {
    deserializer = new JsonDateDeserializer();
  }

  @Test
  @DisplayName("Should deserialize ISO formatted string to LocalDateTime")
  void testDeserialize_Valid() throws IOException {
    String dateString = "2024-11-29T15:30:45";
    TextNode textNode = new TextNode(dateString);

    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);

    LocalDateTime result = deserializer.deserialize(jsonParser, deserializationContext);

    assertNotNull(result);
    assertEquals(LocalDateTime.of(2024, 11, 29, 15, 30, 45), result);
  }

  @Test
  @DisplayName("Should deserialize midnight correctly")
  void testDeserialize_Midnight() throws IOException {
    String dateString = "2024-01-01T00:00:00";
    TextNode textNode = new TextNode(dateString);

    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);

    LocalDateTime result = deserializer.deserialize(jsonParser, deserializationContext);

    assertEquals(LocalDateTime.of(2024, 1, 1, 0, 0, 0), result);
  }

  @Test
  @DisplayName("Should deserialize with nanoseconds")
  void testDeserialize_WithNanoseconds() throws IOException {
    String dateString = "2024-06-15T12:30:45.123456789";
    TextNode textNode = new TextNode(dateString);

    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);

    LocalDateTime result = deserializer.deserialize(jsonParser, deserializationContext);

    assertEquals(LocalDateTime.of(2024, 6, 15, 12, 30, 45, 123456789), result);
  }

  @Test
  @DisplayName("Should deserialize without seconds")
  void testDeserialize_WithoutSeconds() throws IOException {
    String dateString = "2024-06-15T12:30";
    TextNode textNode = new TextNode(dateString);

    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);

    LocalDateTime result = deserializer.deserialize(jsonParser, deserializationContext);

    assertEquals(LocalDateTime.of(2024, 6, 15, 12, 30, 0), result);
  }

  @Test
  @DisplayName("Should deserialize leap year date")
  void testDeserialize_LeapYear() throws IOException {
    String dateString = "2024-02-29T10:15:30";
    TextNode textNode = new TextNode(dateString);

    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);

    LocalDateTime result = deserializer.deserialize(jsonParser, deserializationContext);

    assertEquals(LocalDateTime.of(2024, 2, 29, 10, 15, 30), result);
  }

  @Test
  @DisplayName("Should deserialize end of day correctly")
  void testDeserialize_EndOfDay() throws IOException {
    String dateString = "2024-12-31T23:59:59";
    TextNode textNode = new TextNode(dateString);

    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);

    LocalDateTime result = deserializer.deserialize(jsonParser, deserializationContext);

    assertEquals(LocalDateTime.of(2024, 12, 31, 23, 59, 59), result);
  }

  @Test
  @DisplayName("Should handle codec and readTree calls correctly")
  void testDeserialize_VerifyMethodCalls() throws IOException {
    String dateString = "2024-06-15T12:00:00";
    TextNode textNode = new TextNode(dateString);

    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);

    deserializer.deserialize(jsonParser, deserializationContext);

    verify(jsonParser).getCodec();
    verify(objectCodec).readTree(jsonParser);
  }
}

@ExtendWith(MockitoExtension.class)
@DisplayName("Serializer/Deserializer Round-Trip Tests")
class JsonDateSerializerDeserializerRoundTripTest {

  private JsonDateSerializer serializer;
  private JsonDateDeserializer deserializer;

  @Mock private JsonGenerator jsonGenerator;

  @Mock private SerializerProvider serializerProvider;

  @Mock private JsonParser jsonParser;

  @Mock private DeserializationContext deserializationContext;

  @Mock private ObjectCodec objectCodec;

  @BeforeEach
  void setUp() {
    serializer = new JsonDateSerializer();
    deserializer = new JsonDateDeserializer();
  }

  @Test
  @DisplayName("Should maintain date integrity through serialize/deserialize cycle")
  void testRoundTrip() throws IOException {
    LocalDateTime original = LocalDateTime.of(2024, 6, 15, 10, 30, 45);
    ArgumentCaptor<String> stringCaptor = ArgumentCaptor.forClass(String.class);

    // Serialize
    serializer.serialize(original, jsonGenerator, serializerProvider);
    verify(jsonGenerator).writeString(stringCaptor.capture());
    String serialized = stringCaptor.getValue();

    // Extract just the LocalDateTime part (without timezone)
    String isoString = serialized.substring(0, 19); // "2024-06-15T10:30:45"
    TextNode textNode = new TextNode(isoString);

    // Deserialize
    when(jsonParser.getCodec()).thenReturn(objectCodec);
    when(objectCodec.readTree(jsonParser)).thenReturn(textNode);
    LocalDateTime deserialized = deserializer.deserialize(jsonParser, deserializationContext);

    assertEquals(original, deserialized);
  }

  @Test
  @DisplayName("Should handle multiple dates in round-trip")
  void testRoundTrip_MultipleDates() throws IOException {
    LocalDateTime[] dates = {
      LocalDateTime.of(2024, 1, 1, 0, 0, 0),
      LocalDateTime.of(2024, 6, 15, 12, 30, 45),
      LocalDateTime.of(2024, 12, 31, 23, 59, 59)
    };

    for (LocalDateTime original : dates) {
      ArgumentCaptor<String> stringCaptor = ArgumentCaptor.forClass(String.class);

      serializer.serialize(original, jsonGenerator, serializerProvider);
      verify(jsonGenerator, atLeastOnce()).writeString(stringCaptor.capture());

      String serialized = stringCaptor.getValue();
      String isoString = serialized.substring(0, 19);
      TextNode textNode = new TextNode(isoString);

      when(jsonParser.getCodec()).thenReturn(objectCodec);
      when(objectCodec.readTree(jsonParser)).thenReturn(textNode);
      LocalDateTime deserialized = deserializer.deserialize(jsonParser, deserializationContext);

      assertEquals(original, deserialized, "Failed for date: " + original);
    }
  }
}
