package com.travelaide.email.acs;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AzureEmailConfigTest {

  @Test
  void propertiesValidation_missingConnectionString_throws() {
    AzureEmailProperties props = new AzureEmailProperties();
    props.setSenderAddress("sender@example.com");

    AzureEmailConfig cfg = new AzureEmailConfig();

    IllegalStateException ex =
        assertThrows(IllegalStateException.class, () -> cfg.azureEmailClient(props));
    assertTrue(ex.getMessage().toLowerCase().contains("connection string"));
  }

  @Test
  void propertiesValidation_missingSender_throws() {
    AzureEmailProperties props = new AzureEmailProperties();
    props.setConnectionString("endpoint=abc;accesskey=def");

    AzureEmailConfig cfg = new AzureEmailConfig();

    IllegalStateException ex =
        assertThrows(IllegalStateException.class, () -> cfg.azureEmailClient(props));
    assertTrue(ex.getMessage().toLowerCase().contains("sender address"));
  }
}
