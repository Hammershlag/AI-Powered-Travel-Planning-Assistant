package com.travelaide.email.acs;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.EmailClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
@ConditionalOnProperty(
    name = "azure.communication.email.enabled",
    havingValue = "true",
    matchIfMissing = true)
@Slf4j
public class AzureEmailConfig {

  @Bean
  public EmailClient azureEmailClient(AzureEmailProperties properties) {
    log.info("Initializing Azure Email Client");

    if (properties.getConnectionString() == null || properties.getConnectionString().isEmpty()) {
      throw new IllegalStateException(
          "Azure Communication Services connection string is not configured. "
              + "Please set azure.communication.email.connection-string property.");
    }

    if (properties.getSenderAddress() == null || properties.getSenderAddress().isEmpty()) {
      throw new IllegalStateException(
          "Azure email sender address is not configured. "
              + "Please set azure.communication.email.sender-address property.");
    }

    return new EmailClientBuilder()
        .connectionString(properties.getConnectionString())
        .buildClient();
  }
}
