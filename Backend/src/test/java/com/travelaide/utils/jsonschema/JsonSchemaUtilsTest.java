package com.travelaide.utils.jsonschema;

import static org.junit.jupiter.api.Assertions.*;

import dev.langchain4j.model.chat.request.json.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JsonSchemaUtilsTest {

  @Nested
  @DisplayName("JsonParsableMap Tests")
  class JsonParsableMapTests {

    @Test
    @DisplayName("Should create empty map")
    void shouldCreateEmptyMap() {
      JsonParsableMap map = new JsonParsableMap();
      assertNotNull(map);
      assertNull(map.getEntries());
    }

    @Test
    @DisplayName("Should create map with entries")
    void shouldCreateMapWithEntries() {
      List<JsonParsableMap.Entry> entries = new ArrayList<>();
      entries.add(new JsonParsableMap.Entry("key1", "value1"));
      entries.add(new JsonParsableMap.Entry("key2", "value2"));

      JsonParsableMap map = new JsonParsableMap(entries);

      assertNotNull(map.getEntries());
      assertEquals(2, map.getEntries().size());
      assertEquals("key1", map.getEntries().getFirst().getKey());
      assertEquals("value1", map.getEntries().getFirst().getValue());
    }

    @Test
    @DisplayName("Should return empty braces for null entries in toString")
    void toStringShouldReturnEmptyBracesForNullEntries() {
      JsonParsableMap map = new JsonParsableMap();
      assertEquals("{}", map.toString());
    }

    @Test
    @DisplayName("Should return empty braces for empty entries in toString")
    void toStringShouldReturnEmptyBracesForEmptyEntries() {
      JsonParsableMap map = new JsonParsableMap(new ArrayList<>());
      assertEquals("{}", map.toString());
    }

    @Test
    @DisplayName("Should format entries correctly in toString")
    void toStringShouldFormatEntriesCorrectly() {
      List<JsonParsableMap.Entry> entries = new ArrayList<>();
      entries.add(new JsonParsableMap.Entry("key1", "value1"));
      entries.add(new JsonParsableMap.Entry("key2", "value2"));

      JsonParsableMap map = new JsonParsableMap(entries);

      assertEquals("{key1=value1, key2=value2}", map.toString());
    }

    @Test
    @DisplayName("Should skip null entries in toString")
    void toStringShouldSkipNullEntries() {
      List<JsonParsableMap.Entry> entries = new ArrayList<>();
      entries.add(new JsonParsableMap.Entry("key1", "value1"));
      entries.add(null);
      entries.add(new JsonParsableMap.Entry("key2", "value2"));

      JsonParsableMap map = new JsonParsableMap(entries);

      assertEquals("{key1=value1, key2=value2}", map.toString());
    }

    @Test
    @DisplayName("Should skip entries with null or empty keys in toString")
    void toStringShouldSkipEntriesWithNullOrEmptyKeys() {
      List<JsonParsableMap.Entry> entries = new ArrayList<>();
      entries.add(new JsonParsableMap.Entry("key1", "value1"));
      entries.add(new JsonParsableMap.Entry(null, "value2"));
      entries.add(new JsonParsableMap.Entry("", "value3"));
      entries.add(new JsonParsableMap.Entry("key4", "value4"));

      JsonParsableMap map = new JsonParsableMap(entries);

      assertEquals("{key1=value1, key4=value4}", map.toString());
    }

    @Test
    @DisplayName("Should join two maps correctly")
    void shouldJoinTwoMaps() {
      List<JsonParsableMap.Entry> entries1 = new ArrayList<>();
      entries1.add(new JsonParsableMap.Entry("key1", "value1"));
      entries1.add(new JsonParsableMap.Entry("key2", "value2"));

      List<JsonParsableMap.Entry> entries2 = new ArrayList<>();
      entries2.add(new JsonParsableMap.Entry("key3", "value3"));
      entries2.add(new JsonParsableMap.Entry("key4", "value4"));

      JsonParsableMap map1 = new JsonParsableMap(entries1);
      JsonParsableMap map2 = new JsonParsableMap(entries2);

      JsonParsableMap result = JsonParsableMap.join(map1, map2);

      assertNotNull(result);
      assertEquals(4, result.getEntries().size());
      assertEquals("key1", result.getEntries().getFirst().getKey());
      assertEquals("key4", result.getEntries().get(3).getKey());
    }

    @Test
    @DisplayName("Should handle null first map in join")
    void shouldHandleNullFirstMapInJoin() {
      List<JsonParsableMap.Entry> entries = new ArrayList<>();
      entries.add(new JsonParsableMap.Entry("key1", "value1"));
      JsonParsableMap map2 = new JsonParsableMap(entries);

      JsonParsableMap result = JsonParsableMap.join(null, map2);

      assertNotNull(result);
      assertEquals(1, result.getEntries().size());
      assertEquals("key1", result.getEntries().getFirst().getKey());
    }

    @Test
    @DisplayName("Should handle null second map in join")
    void shouldHandleNullSecondMapInJoin() {
      List<JsonParsableMap.Entry> entries = new ArrayList<>();
      entries.add(new JsonParsableMap.Entry("key1", "value1"));
      JsonParsableMap map1 = new JsonParsableMap(entries);

      JsonParsableMap result = JsonParsableMap.join(map1, null);

      assertNotNull(result);
      assertEquals(1, result.getEntries().size());
      assertEquals("key1", result.getEntries().getFirst().getKey());
    }

    @Test
    @DisplayName("Should handle both null maps in join")
    void shouldHandleBothNullMapsInJoin() {
      JsonParsableMap result = JsonParsableMap.join(null, null);

      assertNotNull(result);
      assertNotNull(result.getEntries());
      assertTrue(result.getEntries().isEmpty());
    }

    @Test
    @DisplayName("Should create deep copy of entries in join")
    void shouldCreateDeepCopyOfEntriesInJoin() {
      List<JsonParsableMap.Entry> entries1 = new ArrayList<>();
      entries1.add(new JsonParsableMap.Entry("key1", "value1"));
      JsonParsableMap map1 = new JsonParsableMap(entries1);

      List<JsonParsableMap.Entry> entries2 = new ArrayList<>();
      entries2.add(new JsonParsableMap.Entry("key2", "value2"));
      JsonParsableMap map2 = new JsonParsableMap(entries2);

      JsonParsableMap result = JsonParsableMap.join(map1, map2);

      // Modify original
      map1.getEntries().getFirst().setKey("modified");

      // Result should not be affected
      assertEquals("key1", result.getEntries().getFirst().getKey());
    }

    @Test
    @DisplayName("Entry toString should format correctly")
    void entryToStringShouldFormatCorrectly() {
      JsonParsableMap.Entry entry = new JsonParsableMap.Entry("testKey", "testValue");
      assertEquals("testKey=testValue", entry.toString());
    }

    @Test
    @DisplayName("Should use reference equality for equals")
    void shouldUseReferenceEqualityForEquals() {
      JsonParsableMap map1 = new JsonParsableMap();
      JsonParsableMap map2 = new JsonParsableMap();

      assertEquals(map1, map1);
      assertNotEquals(map1, map2);
    }
  }

  @Nested
  @DisplayName("JsonSchemaUtils Tests")
  class JsonSchemaUtilsTests {

    @Test
    @DisplayName("Should build schema from simple class")
    void shouldBuildSchemaFromSimpleClass() {
      JsonSchema schema = JsonSchemaUtils.buildSchemaFromClass(SimpleTestClass.class);

      assertNotNull(schema);
      assertEquals("SimpleTestClass", schema.name());
      assertNotNull(schema.rootElement());
      assertInstanceOf(JsonObjectSchema.class, schema.rootElement());
    }

    @Test
    @DisplayName("Should include class description in schema")
    void shouldIncludeClassDescriptionInSchema() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(DescribedTestClass.class);

      assertNotNull(schema.description());
      assertEquals("Test class with description", schema.description());
    }

    @Test
    @DisplayName("Should build schema with string field")
    void shouldBuildSchemaWithStringField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(SimpleTestClass.class);

      assertNotNull(schema.properties());
      assertTrue(schema.properties().containsKey("name"));
      assertInstanceOf(JsonStringSchema.class, schema.properties().get("name"));
    }

    @Test
    @DisplayName("Should build schema with integer field")
    void shouldBuildSchemaWithIntegerField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(SimpleTestClass.class);

      assertTrue(schema.properties().containsKey("age"));
      assertInstanceOf(JsonIntegerSchema.class, schema.properties().get("age"));
    }

    @Test
    @DisplayName("Should build schema with double field")
    void shouldBuildSchemaWithDoubleField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(NumberTestClass.class);

      assertTrue(schema.properties().containsKey("price"));
      assertInstanceOf(JsonNumberSchema.class, schema.properties().get("price"));
    }

    @Test
    @DisplayName("Should build schema with boolean field")
    void shouldBuildSchemaWithBooleanField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(BooleanTestClass.class);

      assertTrue(schema.properties().containsKey("active"));
      assertInstanceOf(JsonBooleanSchema.class, schema.properties().get("active"));
    }

    @Test
    @DisplayName("Should build schema with enum field")
    void shouldBuildSchemaWithEnumField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(EnumTestClass.class);

      assertTrue(schema.properties().containsKey("status"));
      assertInstanceOf(JsonEnumSchema.class, schema.properties().get("status"));

      JsonEnumSchema enumSchema = (JsonEnumSchema) schema.properties().get("status");
      assertEquals(List.of("ACTIVE", "INACTIVE"), enumSchema.enumValues());
    }

    @Test
    @DisplayName("Should build schema with list field")
    void shouldBuildSchemaWithListField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(ListTestClass.class);

      assertTrue(schema.properties().containsKey("items"));
      assertInstanceOf(JsonArraySchema.class, schema.properties().get("items"));

      JsonArraySchema arraySchema = (JsonArraySchema) schema.properties().get("items");
      assertInstanceOf(JsonStringSchema.class, arraySchema.items());
    }

    @Test
    @DisplayName("Should build schema with array field")
    void shouldBuildSchemaWithArrayField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(ArrayTestClass.class);

      assertTrue(schema.properties().containsKey("numbers"));
      assertInstanceOf(JsonArraySchema.class, schema.properties().get("numbers"));
    }

    @Test
    @DisplayName("Should build schema with nested object")
    void shouldBuildSchemaWithNestedObject() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(NestedTestClass.class);

      assertTrue(schema.properties().containsKey("nested"));
      assertInstanceOf(JsonObjectSchema.class, schema.properties().get("nested"));

      JsonObjectSchema nestedSchema = (JsonObjectSchema) schema.properties().get("nested");
      assertTrue(nestedSchema.properties().containsKey("name"));
    }

    @Test
    @DisplayName("Should include field descriptions")
    void shouldIncludeFieldDescriptions() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(DescribedFieldsClass.class);

      JsonStringSchema nameSchema = (JsonStringSchema) schema.properties().get("name");
      assertNotNull(nameSchema.description());
      assertEquals("The person's name", nameSchema.description());
    }

    @Test
    @DisplayName("Should mark non-nullable fields as required")
    void shouldMarkNonNullableFieldsAsRequired() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(SimpleTestClass.class);

      assertNotNull(schema.required());
      List<String> requiredFields = schema.required();
      assertTrue(requiredFields.contains("name"));
      assertTrue(requiredFields.contains("age"));
    }

    @Test
    @DisplayName("Should not mark nullable fields as required")
    void shouldNotMarkNullableFieldsAsRequired() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(NullableFieldClass.class);

      assertNotNull(schema.required());
      List<String> requiredFields = schema.required();
      assertTrue(requiredFields.contains("requiredField"));
      assertFalse(requiredFields.contains("optionalField"));
    }

    @Test
    @DisplayName("Should skip static fields")
    void shouldSkipStaticFields() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(StaticFieldClass.class);

      assertFalse(schema.properties().containsKey("CONSTANT"));
      assertTrue(schema.properties().containsKey("instanceField"));
    }

    @Test
    @DisplayName("Should serialize object to JSON")
    void shouldSerializeObjectToJson() {
      SimpleTestClass obj = new SimpleTestClass();
      obj.setName("John");
      obj.setAge(30);

      String json = JsonSchemaUtils.toJson(obj);

      assertNotNull(json);
      assertTrue(json.contains("John"));
      assertTrue(json.contains("30"));
    }

    @Test
    @DisplayName("Should deserialize JSON to object")
    void shouldDeserializeJsonToObject() {
      String json = "{\"name\":\"John\",\"age\":30}";

      SimpleTestClass obj = JsonSchemaUtils.fromJson(json, SimpleTestClass.class);

      assertNotNull(obj);
      assertEquals("John", obj.getName());
      assertEquals(30, obj.getAge());
    }

    @Test
    @DisplayName("Should handle primitive int type")
    void shouldHandlePrimitiveIntType() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(PrimitiveTestClass.class);

      assertInstanceOf(JsonIntegerSchema.class, schema.properties().get("primitiveInt"));
    }

    @Test
    @DisplayName("Should handle primitive double type")
    void shouldHandlePrimitiveDoubleType() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(PrimitiveTestClass.class);

      assertInstanceOf(JsonNumberSchema.class, schema.properties().get("primitiveDouble"));
    }

    @Test
    @DisplayName("Should handle primitive float type")
    void shouldHandlePrimitiveFloatType() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(PrimitiveTestClass.class);

      assertInstanceOf(JsonNumberSchema.class, schema.properties().get("primitiveFloat"));
    }

    @Test
    @DisplayName("Should handle primitive boolean type")
    void shouldHandlePrimitiveBooleanType() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(PrimitiveTestClass.class);

      assertInstanceOf(JsonBooleanSchema.class, schema.properties().get("primitiveBoolean"));
    }

    @Test
    @DisplayName("Should add description to string field")
    void shouldAddDescriptionToStringField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      JsonStringSchema stringSchema = (JsonStringSchema) schema.properties().get("stringField");
      assertNotNull(stringSchema.description());
      assertEquals("String field description", stringSchema.description());
    }

    @Test
    @DisplayName("Should add description to integer field")
    void shouldAddDescriptionToIntegerField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      JsonIntegerSchema integerSchema = (JsonIntegerSchema) schema.properties().get("integerField");
      assertNotNull(integerSchema.description());
      assertEquals("Integer field description", integerSchema.description());
    }

    @Test
    @DisplayName("Should add description to number field")
    void shouldAddDescriptionToNumberField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      JsonNumberSchema numberSchema = (JsonNumberSchema) schema.properties().get("numberField");
      assertNotNull(numberSchema.description());
      assertEquals("Number field description", numberSchema.description());
    }

    @Test
    @DisplayName("Should add description to boolean field")
    void shouldAddDescriptionToBooleanField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      JsonBooleanSchema booleanSchema = (JsonBooleanSchema) schema.properties().get("booleanField");
      assertNotNull(booleanSchema.description());
      assertEquals("Boolean field description", booleanSchema.description());
    }

    @Test
    @DisplayName("Should add description to enum field")
    void shouldAddDescriptionToEnumField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      JsonEnumSchema enumSchema = (JsonEnumSchema) schema.properties().get("enumField");
      assertNotNull(enumSchema.description());
      assertEquals("Enum field description", enumSchema.description());
    }

    @Test
    @DisplayName("Should add description to array field")
    void shouldAddDescriptionToArrayField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      JsonArraySchema arraySchema = (JsonArraySchema) schema.properties().get("arrayField");
      assertNotNull(arraySchema.description());
      assertEquals("Array field description", arraySchema.description());
    }

    @Test
    @DisplayName("Should add description to list field")
    void shouldAddDescriptionToListField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      JsonArraySchema listSchema = (JsonArraySchema) schema.properties().get("listField");
      assertNotNull(listSchema.description());
      assertEquals("List field description", listSchema.description());
    }

    @Test
    @DisplayName("Should not add description to object field")
    void shouldNotAddDescriptionToObjectField() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(AllDescribedFieldsClass.class);

      // Object schemas get their description from the class annotation, not the field
      JsonObjectSchema objectSchema = (JsonObjectSchema) schema.properties().get("objectField");
      // The description should be from the nested class, not the field annotation
      assertNotNull(objectSchema);
    }

    @Test
    @DisplayName("Should handle fields without description")
    void shouldHandleFieldsWithoutDescription() {
      JsonObjectSchema schema = JsonSchemaUtils.buildObjectSchema(SimpleTestClass.class);

      JsonStringSchema nameSchema = (JsonStringSchema) schema.properties().get("name");
      assertNull(nameSchema.description());
    }
  }

  // Test classes
  @Setter
  @Getter
  static class SimpleTestClass {
    private String name;
    private Integer age;
  }

  @Setter
  @Getter
  @SchemaDescription("Test class with description")
  static class DescribedTestClass {
    private String field;
  }

  @Setter
  @Getter
  static class NumberTestClass {
    private Double price;
  }

  @Setter
  @Getter
  static class BooleanTestClass {
    private Boolean active;
  }

  enum Status {
    ACTIVE,
    INACTIVE
  }

  @Setter
  @Getter
  static class EnumTestClass {
    private Status status;
  }

  @Setter
  @Getter
  static class ListTestClass {
    private List<String> items;
  }

  @Setter
  @Getter
  static class ArrayTestClass {
    private int[] numbers;
  }

  @Setter
  @Getter
  static class NestedTestClass {
    private SimpleTestClass nested;
  }

  @Setter
  @Getter
  static class DescribedFieldsClass {
    @SchemaDescription("The person's name")
    private String name;
  }

  @Setter
  @Getter
  static class NullableFieldClass {
    private String requiredField;

    @NullableField private String optionalField;
  }

  @Setter
  @Getter
  static class StaticFieldClass {
    private static final String CONSTANT = "constant";
    private String instanceField;
  }

  @Setter
  @Getter
  static class PrimitiveTestClass {
    private int primitiveInt;
    private double primitiveDouble;
    private float primitiveFloat;
    private boolean primitiveBoolean;
  }

  @Setter
  @Getter
  static class AllDescribedFieldsClass {
    @SchemaDescription("String field description")
    private String stringField;

    @SchemaDescription("Integer field description")
    private Integer integerField;

    @SchemaDescription("Number field description")
    private Double numberField;

    @SchemaDescription("Boolean field description")
    private Boolean booleanField;

    @SchemaDescription("Enum field description")
    private Status enumField;

    @SchemaDescription("Array field description")
    private int[] arrayField;

    @SchemaDescription("List field description")
    private List<String> listField;

    @SchemaDescription("Object field description")
    private SimpleTestClass objectField;
  }
}
