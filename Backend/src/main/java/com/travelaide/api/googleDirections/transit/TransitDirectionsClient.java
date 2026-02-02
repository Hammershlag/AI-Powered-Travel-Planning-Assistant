package com.travelaide.api.googleDirections.transit;

import com.travelaide.api.googleDirections.GoogleDirectionsClient;
import com.travelaide.api.googleDirections.TravelMode;
import org.springframework.stereotype.Service;

@Service
public class TransitDirectionsClient extends GoogleDirectionsClient {

  @Override
  protected TravelMode getTravelMode() {
    return TravelMode.TRANSIT;
  }
}
