package com.travelaide.api.serpapi.hotels;

import com.travelaide.utils.jsonschema.NullableField;
import com.travelaide.utils.jsonschema.SchemaDescription;
import java.io.Serializable;
import java.util.Currency;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelSearchParams implements Serializable {

  @SchemaDescription(
      "Search query that MUST include the destination/location. Format: '[destination/city/region]' or '[destination/city/region] [hotel type]'. Example: 'Greece beach hotels' or 'Athens'. Never omit the destination.")
  private String query;

  @SchemaDescription("Check-in date in YYYY-MM-DD format.")
  private String checkInDate;

  @SchemaDescription("Check-out date in YYYY-MM-DD format.")
  private String checkOutDate;

  @NullableField
  @SchemaDescription("Number of adults (default: 1).")
  private int adults = 1;

  @NullableField
  @SchemaDescription("Include vacation rentals in search results (default: false).")
  private Boolean vacationRentals = false;

  @NullableField
  @SchemaDescription("Currency code (e.g., 'USD', 'EUR'). Default: 'USD'.")
  private Currency currency = Currency.getInstance("USD");

  @NullableField
  @SchemaDescription("Localization language code (e.g., 'en' for English'). Default: 'en'.")
  private String hl = Locale.ENGLISH.getLanguage();

  @NullableField
  @SchemaDescription("Localization country code (e.g., 'us' for United States'). Default: 'us'.")
  private String gl = Locale.US.getCountry().toLowerCase();

  public HotelSearchParams(String query, String checkInDate, String checkOutDate) {
    this.query = query;
    this.checkInDate = checkInDate;
    this.checkOutDate = checkOutDate;
  }
}
