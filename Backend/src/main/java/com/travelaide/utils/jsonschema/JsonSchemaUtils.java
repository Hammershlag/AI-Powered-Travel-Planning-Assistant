package com.travelaide.utils.jsonschema;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.request.json.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collection;
import lombok.SneakyThrows;

public class JsonSchemaUtils {

  private static final ObjectMapper objectMapper = new ObjectMapper();

  public static JsonSchema buildSchemaFromClass(Class<?> clazz) {
    return JsonSchema.builder()
        .name(clazz.getSimpleName())
        .rootElement(buildObjectSchema(clazz))
        .build();
  }

  public static JsonObjectSchema buildObjectSchema(Class<?> clazz) {
    JsonObjectSchema.Builder builder = JsonObjectSchema.builder();

    // Add class-level description if present
    if (clazz.isAnnotationPresent(SchemaDescription.class)) {
      builder.description(clazz.getAnnotation(SchemaDescription.class).value());
    }

    for (Field field : clazz.getDeclaredFields()) {
      if (Modifier.isStatic(field.getModifiers()) || field.getType().isSynthetic()) {
        continue;
      }

      Class<?> fieldType = field.getType();
      String fieldDescription =
          field.isAnnotationPresent(SchemaDescription.class)
              ? field.getAnnotation(SchemaDescription.class).value()
              : null;

      if (Collection.class.isAssignableFrom(fieldType)) {
        Class<?> genericType = Object.class;
        if (field.getGenericType() instanceof ParameterizedType parameterizedType) {
          Type typeArg = parameterizedType.getActualTypeArguments()[0];
          if (typeArg instanceof Class<?> c) {
            genericType = c;
          }
        }
        JsonArraySchema.Builder arrayBuilder =
            JsonArraySchema.builder().items(buildElementSchemaElement(genericType));

        if (fieldDescription != null) {
          arrayBuilder.description(fieldDescription);
        }

        builder.addProperty(field.getName(), arrayBuilder.build());
      } else if (fieldType.isArray()) {
        JsonArraySchema.Builder arrayBuilder =
            JsonArraySchema.builder()
                .items(buildElementSchemaElement(fieldType.getComponentType()));

        if (fieldDescription != null) {
          arrayBuilder.description(fieldDescription);
        }

        builder.addProperty(field.getName(), arrayBuilder.build());
      } else {
        JsonSchemaElement element = buildElementSchemaElement(fieldType);

        // Add description to the schema element if possible
        if (fieldDescription != null) {
          element = addDescriptionToElement(element, fieldDescription);
        }

        builder.addProperty(field.getName(), element);
      }
    }

    builder.required(
        Arrays.stream(clazz.getDeclaredFields())
            .filter(f -> !f.isAnnotationPresent(NullableField.class))
            .filter(f -> !Modifier.isStatic(f.getModifiers()) && !f.getType().isSynthetic())
            .map(Field::getName)
            .toArray(String[]::new));

    return builder.build();
  }

  private static JsonSchemaElement buildElementSchemaElement(Class<?> fieldType) {
    if (String.class.equals(fieldType)) {
      return JsonStringSchema.builder().build();
    } else if (Integer.class.equals(fieldType) || int.class.equals(fieldType)) {
      return JsonIntegerSchema.builder().build();
    } else if (Double.class.equals(fieldType)
        || double.class.equals(fieldType)
        || Float.class.equals(fieldType)
        || float.class.equals(fieldType)) {
      return JsonNumberSchema.builder().build();
    } else if (Boolean.class.equals(fieldType) || boolean.class.equals(fieldType)) {
      return JsonBooleanSchema.builder().build();
    } else if (fieldType.isEnum()) {
      return JsonEnumSchema.builder()
          .enumValues(
              Arrays.stream(fieldType.getEnumConstants())
                  .map(Object::toString)
                  .toArray(String[]::new))
          .build();
    } else if (fieldType.getPackageName().startsWith("java.")) {
      return JsonStringSchema.builder().build();
    } else {
      return buildObjectSchema(fieldType);
    }
  }

  private static JsonSchemaElement addDescriptionToElement(
      JsonSchemaElement element, String description) {
    // Use instanceof to add description based on element type
    if (element instanceof JsonStringSchema) {
      return JsonStringSchema.builder().description(description).build();
    } else if (element instanceof JsonIntegerSchema) {
      return JsonIntegerSchema.builder().description(description).build();
    } else if (element instanceof JsonNumberSchema) {
      return JsonNumberSchema.builder().description(description).build();
    } else if (element instanceof JsonBooleanSchema) {
      return JsonBooleanSchema.builder().description(description).build();
    } else if (element instanceof JsonEnumSchema enumSchema) {
      return JsonEnumSchema.builder()
          .enumValues(enumSchema.enumValues())
          .description(description)
          .build();
    } else if (element instanceof JsonObjectSchema) {
      // For object schemas, description is already added in buildObjectSchema
      return element;
    }
    return element;
  }

  @SneakyThrows
  public static String toJson(Object obj) {
    return objectMapper.writeValueAsString(obj);
  }

  @SneakyThrows
  public static <T> T fromJson(String json, Class<T> clazz) {
    return objectMapper.readValue(json, clazz);
  }
}
