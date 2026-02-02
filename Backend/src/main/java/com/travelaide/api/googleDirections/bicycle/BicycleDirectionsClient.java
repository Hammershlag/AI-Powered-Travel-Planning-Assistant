package com.travelaide.api.googleDirections.bicycle;

import com.travelaide.api.googleDirections.GoogleDirectionsClient;
import com.travelaide.api.googleDirections.TravelMode;
import org.springframework.stereotype.Service;

@Service
public class BicycleDirectionsClient extends GoogleDirectionsClient {

  @Override
  protected TravelMode getTravelMode() {
    return TravelMode.BICYCLING;
  }
}
