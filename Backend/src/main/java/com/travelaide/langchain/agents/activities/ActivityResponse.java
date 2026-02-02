package com.travelaide.langchain.agents.activities;

import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityResponse implements Serializable {

  @SchemaDescription("List of attractions suggested for the user")
  private List<Attraction> attractions;

  @SchemaDescription("Optional informational message, e.g., when no results are found")
  @NullableField
  private String message;

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Attraction implements Serializable {

    @SchemaDescription("Attraction name")
    private String name;

    @SchemaDescription("Brief description of the attraction")
    private String description;

    @SchemaDescription("Location or address of the attraction")
    private String location;

    @SchemaDescription("Pricing details or notes about costs")
    private String priceInfo;

    @SchemaDescription("Opening hours or availability")
    private String hours;

    @SchemaDescription("Official website or booking URL")
    private String url;

    @SchemaDescription("Average user rating if available")
    @NullableField
    private Double rating;
  }
}
