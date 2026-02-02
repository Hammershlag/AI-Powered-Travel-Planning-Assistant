package com.travelaide.api.googleDirections;

public enum TravelMode {
  DRIVING,
  WALKING,
  BICYCLING,
  TRANSIT;

  @Override
  public String toString() {
    return this.name().toLowerCase();
  }
}
