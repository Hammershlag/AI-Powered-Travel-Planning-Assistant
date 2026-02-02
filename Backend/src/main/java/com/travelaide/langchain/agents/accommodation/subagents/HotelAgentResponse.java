package com.travelaide.langchain.agents.accommodation.subagents;

import com.travelaide.api.serpapi.hotels.CleanedHotel;
import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelAgentResponse implements Serializable {

  @NullableField
  @SchemaDescription("If no hotels are provided provide explanation in this field")
  public String message;

  @SchemaDescription("List of hotels")
  List<CleanedHotel> hotels;
}
