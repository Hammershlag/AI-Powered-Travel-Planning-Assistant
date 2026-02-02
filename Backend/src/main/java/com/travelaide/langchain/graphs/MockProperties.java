package com.travelaide.langchain.graphs;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "mock")
@Getter
@Setter
public class MockProperties {

  private EnabledWrapper activities = new EnabledWrapper();
  private EnabledWrapper transportation = new EnabledWrapper();
  private EnabledWrapper accommodation = new EnabledWrapper();
  private EnabledWrapper negotiations = new EnabledWrapper();
  private EnabledWrapper skipToNegotiations = new EnabledWrapper();

  @Getter
  @Setter
  public static class EnabledWrapper {
    private boolean enabled;
  }

  public boolean isActivitiesEnabled() {
    return activities.isEnabled();
  }

  public boolean isTransportationEnabled() {
    return transportation.isEnabled();
  }

  public boolean isAccommodationEnabled() {
    return accommodation.isEnabled();
  }

  public boolean isNegotiationsEnabled() {
    return negotiations.isEnabled();
  }

  public boolean isSkipToNegotiationsEnabled() {
    return skipToNegotiations.isEnabled();
  }
}
