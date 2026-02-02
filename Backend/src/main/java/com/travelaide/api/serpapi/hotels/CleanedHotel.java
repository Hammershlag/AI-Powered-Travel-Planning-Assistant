package com.travelaide.api.serpapi.hotels;

import com.travelaide.utils.GpsCoordinates;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CleanedHotel implements Serializable {

  @SchemaDescription("Name of the hotel.")
  private String name;

  @SchemaDescription("Direct URL to the hotel detail page.")
  private String url;

  @SchemaDescription("Lowest nightly rate extracted from SerpAPI, formatted as a string.")
  private String ratePerNight;

  @SchemaDescription("Lowest total stay cost extracted from SerpAPI, formatted as a string.")
  private String totalRate;

  @SchemaDescription("Guest rating score for the property.")
  private String rating;

  @SchemaDescription("Check-in time provided by the hotel, if available.")
  private String checkInTime;

  @SchemaDescription("Check-out time provided by the hotel, if available.")
  private String checkOutTime;

  @SchemaDescription("GPS coordinates of the hotel.")
  private GpsCoordinates gpsCoordinates;

  @Override
  public String toString() {
    return "CleanedHotel{"
        + "name='"
        + name
        + '\''
        + ", url='"
        + url
        + '\''
        + ", ratePerNight='"
        + ratePerNight
        + '\''
        + ", totalRate='"
        + totalRate
        + '\''
        + ", rating='"
        + rating
        + '\''
        + ", checkInTime='"
        + checkInTime
        + '\''
        + ", checkOutTime='"
        + checkOutTime
        + '\''
        + ", gpsCoordinates="
        + gpsCoordinates
        + '}';
  }
}
