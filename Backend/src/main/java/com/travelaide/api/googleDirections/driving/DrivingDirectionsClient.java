package com.travelaide.api.googleDirections.driving;

import com.travelaide.api.googleDirections.GoogleDirectionsClient;
import com.travelaide.api.googleDirections.TravelMode;
import org.springframework.stereotype.Service;

@Service
public class DrivingDirectionsClient extends GoogleDirectionsClient {

  @Override
  protected TravelMode getTravelMode() {
    return TravelMode.DRIVING;
  }
}
