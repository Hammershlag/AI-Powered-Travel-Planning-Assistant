package com.travelaide.config.langchain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "langchain.models")
public class OpenAiModelsProperties {
  private String baseUrl;
  private String apiKey;
  private Map<String, ModelConfig> definitions;

  @Getter
  @Setter
  public static class ModelConfig {
    private String modelName;
    private double temperature;
    private boolean logRequests;
    private boolean logResponses;
    private Duration timeout;
  }
}
