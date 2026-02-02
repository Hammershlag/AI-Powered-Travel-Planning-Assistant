package com.travelaide.langchain.agents.negotiations;

import com.travelaide.langchain.graphs.negotiations.NarratedDayItinerary;
import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
public class NarratedItineraryResponse implements Serializable {
  private String tripTitle;
  private List<NarratedDayItinerary> days;

  @NullableField
  @SchemaDescription("If you fails to create the itinerary, provide reasons here")
  private String failureReason;
}
