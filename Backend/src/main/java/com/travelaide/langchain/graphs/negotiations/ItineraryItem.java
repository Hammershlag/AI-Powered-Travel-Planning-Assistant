package com.travelaide.langchain.graphs.negotiations;

import com.travelaide.utils.jsonschema.SchemaDescription;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItineraryItem implements Serializable {

  @SchemaDescription("Unique identifier for the item")
  private String id;

  @SchemaDescription("Type of the item (ACCOMMODATION, ACTIVITY, TRANSPORTATION)")
  private ItemType itemType;

  @SchemaDescription("Display name for the item in the itinerary list")
  private String displayName;

  @SchemaDescription("Structured details including price, location, times, and links")
  private ItemDetails details;
}
