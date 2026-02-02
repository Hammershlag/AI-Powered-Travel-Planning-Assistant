package com.travelaide.admin;

import java.util.Set;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthKeyGenerationRequest {
  private String serviceName;
  private String description;
  private Integer expiresInDays;
  private Set<String> allowedIps;
}
