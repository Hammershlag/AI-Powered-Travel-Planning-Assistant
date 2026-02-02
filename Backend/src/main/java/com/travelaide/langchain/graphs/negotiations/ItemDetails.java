package com.travelaide.langchain.graphs.negotiations;

import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemDetails implements Serializable {
  @SchemaDescription("Name of the item (e.g., Hotel name, Activity title)")
  private String name;

  @NullableField
  @SchemaDescription("Brief description or summary of the item")
  private String description;

  @NullableField
  @SchemaDescription("Booking URL, official website, or relevant link")
  private String url;

  @NullableField
  @SchemaDescription("Cost information (e.g., '€84/night', 'Free', '€20')")
  private String price;

  @NullableField
  @SchemaDescription("Rating of the item (e.g., '4.5')")
  private String rating;

  @NullableField
  @SchemaDescription("General location, city, or neighborhood")
  private String location;

  @NullableField
  @SchemaDescription("Specific address or Start Location for transportation")
  private String address;

  @NullableField
  @SchemaDescription("Destination location (specifically for Transportation items)")
  private String endLocation;

  @NullableField
  @SchemaDescription("Opening hours (for Activities)")
  private String openingHours;

  @NullableField
  @SchemaDescription("Check-in time (for Accommodation)")
  private String checkInTime;

  @NullableField
  @SchemaDescription("Check-out time (for Accommodation)")
  private String checkOutTime;

  @NullableField
  @SchemaDescription("Departure time (for Transportation)")
  private String departureTime;

  @NullableField
  @SchemaDescription("Arrival time (for Transportation)")
  private String arrivalTime;

  @NullableField
  @SchemaDescription("List of amenities (e.g., 'WiFi, Pool') or other features")
  private String amenities;

  @NullableField
  @SchemaDescription("Any additional domain-specific information not covered by other fields")
  private String additionalInfo;
}
