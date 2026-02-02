package com.travelaide.utils.jsonschema;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *     Marks a field as optional (nullable) for AI schema generation and JSON parsing. Fields
 *     annotated with this will not be required in the generated schema.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NullableField {}
