package com.travelaide.auth.publickey;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PublicKeyResponse {
  private String publicKey;
  private String keyId;
  private String algorithm;
  private LocalDateTime expiresAt;
  private LocalDateTime issuedAt;
}
