package com.travelaide.email.acs;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Data
@Configuration
@Profile("dev")
@ConfigurationProperties(prefix = "azure.communication.email")
public class AzureEmailProperties {

  private String connectionString;
  private String senderAddress;
  private boolean enabled = true;

  private String senderDisplayName = "";

  private int maxRetries = 3;
  private long retryDelayMs = 1000;
}
