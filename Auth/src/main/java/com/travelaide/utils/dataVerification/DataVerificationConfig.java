package com.travelaide.utils.dataVerification;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataVerificationConfig {

  @Bean
  public DataVerification dataVerification() {
    return new NormalDataVerification();
  }
}
