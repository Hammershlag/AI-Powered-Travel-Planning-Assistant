package com.travelaide.api.googleDirections;

import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoogleDirectionsParams implements Serializable {
  @SchemaDescription("Starting location (address, place name, or lat/lng coordinates).")
  private String origin;

  @SchemaDescription("Final destination (address, place name, or lat/lng coordinates).")
  private String destination;

  @NullableField
  @SchemaDescription("Optional intermediate stops along the route, separated as a list.")
  private List<String> waypoints;

  @NullableField
  @SchemaDescription("Features to avoid on the route (tolls, highways, ferries, or indoor).")
  private List<AvoidFeature> avoid;

  @NullableField
  @SchemaDescription("Language code for the response instructions (e.g., 'en', 'pl', 'es').")
  private String language = "en";

  @NullableField
  @SchemaDescription("Unit system for distance measurements ('metric' or 'imperial').")
  private String units = "metric";

  @NullableField
  @SchemaDescription("Whether to return multiple alternative routes if available.")
  private boolean alternatives;

  @NullableField
  @SchemaDescription("Maximum number of route alternatives to return.")
  private Integer maxRoutes;

}
