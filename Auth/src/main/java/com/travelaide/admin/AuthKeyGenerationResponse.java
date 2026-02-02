package com.travelaide.admin;

import java.util.Set;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthKeyGenerationResponse {
  private String serviceName;
  private String authKey;
  private Set<String> allowedIps;
  private String message;
}
