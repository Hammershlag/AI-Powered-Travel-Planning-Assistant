package com.travelaide.langchain.graphs.negotiations;

import com.travelaide.utils.jsonschema.SchemaDescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DayItinerary implements Serializable {
  private static final long serialVersionUID = 1L;

  @SchemaDescription(
      "The sequential number of the day, MUST start from 1 and increment (e.g., 1, 2, 3)")
  protected int dayNumber;

  @SchemaDescription("A descriptive title for the day (e.g., 'Day 1: Arrival & Check-in')")
  protected String title;

  @SchemaDescription("List of scheduled items for this day")
  protected List<ItineraryItem> items;
}
