package com.travelaide.api.googleDirections.walking;

import com.travelaide.api.googleDirections.GoogleDirectionsClient;
import com.travelaide.api.googleDirections.TravelMode;
import org.springframework.stereotype.Service;

@Service
public class WalkingDirectionsClient extends GoogleDirectionsClient {

  @Override
  protected TravelMode getTravelMode() {
    return TravelMode.WALKING;
  }
}
