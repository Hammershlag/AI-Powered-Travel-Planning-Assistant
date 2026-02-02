package com.travelaide.langchain.agents.transportation.subagents;

import com.travelaide.api.googleDirections.GoogleDirectionsResponse;
import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectionsAgentResponse implements Serializable {
  @NullableField
  @SchemaDescription(
      "If no directions of any travel mode are provided, provide explanation in this field")
  public String message;

  @SchemaDescription("Complete answer with all necessary details for travel")
  GoogleDirectionsResponse directions;
}
