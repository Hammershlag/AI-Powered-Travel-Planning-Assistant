package com.travelaide.langchain.agents.coordinator;

import com.travelaide.utils.jsonschema.JsonParsableMap;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SchemaDescription(
    "Response from the coordinator, includes various domain-specific preferences and general context")
public class CoordinatorResponse implements Serializable {

  @SchemaDescription("Preferences for activities domain")
  private JsonParsableMap activitiesPreferences;

  @SchemaDescription("Preferences for accommodation domain")
  private JsonParsableMap accommodationPreferences;

  @SchemaDescription("Preferences for transportation domain")
  private JsonParsableMap transportationPreferences;

  @SchemaDescription("General context, everything that applies to all domains should be put here")
  private JsonParsableMap generalContext;
}
