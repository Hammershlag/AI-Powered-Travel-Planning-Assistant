package com.travelaide.config.jwt;

import org.springframework.stereotype.Component;

@Component
public class KeyAlgorithmFactory {

  public String getKeyFactoryAlgorithm(String alg) {
    return switch (alg) {
      case "RS256", "RS384", "RS512" -> "RSA";
      case "ES256", "ES384", "ES512" -> "EC";
      default -> throw new IllegalArgumentException("Unsupported algorithm: " + alg);
    };
  }
}
