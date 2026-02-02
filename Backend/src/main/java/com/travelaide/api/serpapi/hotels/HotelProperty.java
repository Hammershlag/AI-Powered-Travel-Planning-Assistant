package com.travelaide.api.serpapi.hotels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.travelaide.utils.GpsCoordinates;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class HotelProperty implements Serializable {

  @SchemaDescription("Name of the hotel or rental property.")
  @JsonProperty("name")
  private String name;

  @SchemaDescription("Direct link to the hotel detail page on Google Hotels.")
  @JsonProperty("link")
  private String link;

  @SchemaDescription("Rate per night (lowest available). May be null if not provided.")
  @JsonProperty("rate_per_night")
  private Rate ratePerNight;

  @SchemaDescription("Total rate for the stay (lowest available). May be null if not provided.")
  @JsonProperty("total_rate")
  private Rate totalRate;

  @SchemaDescription("Guest rating score for the property (e.g., '4.5').")
  @JsonProperty("rating")
  private String rating;

  @SchemaDescription("Check-in time specified by the hotel, if available.")
  @JsonProperty("check_in_time")
  private String checkInTime;

  @SchemaDescription("Check-out time specified by the hotel, if available.")
  @JsonProperty("check_out_time")
  private String checkOutTime;

  @SchemaDescription("GPS coordinates of the hotel (latitude and longitude).")
  @JsonProperty("gps_coordinates")
  private GpsCoordinates gpsCoordinates;
}
