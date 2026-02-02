package com.travelaide.config.jwt;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Component
public class PublicKeyStore {

  private String publicKey;
  private String keyId;
  private String algorithm;
  private LocalDateTime expiresAt;
  private LocalDateTime issuedAt;
}
