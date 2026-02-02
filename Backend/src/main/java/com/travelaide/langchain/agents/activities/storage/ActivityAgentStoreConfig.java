package com.travelaide.langchain.agents.activities.storage;

import java.time.Duration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
@RequiredArgsConstructor
public class ActivityAgentStoreConfig {

  @Value("${cache.attraction.agent.ttl:PT1H}")
  private Duration ttl;

  @Value("${cache.attraction.agent.max-size:100}")
  private int maxValue;
}
