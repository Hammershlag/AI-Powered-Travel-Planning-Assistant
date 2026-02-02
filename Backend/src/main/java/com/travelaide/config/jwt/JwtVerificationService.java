package com.travelaide.config.jwt;

import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

@RequiredArgsConstructor
@Service
@CustomLog
public class JwtVerificationService {

  @Value("${auth.base-url}")
  private String authBaseUrl;

  @Value("${auth.public-key-endpoint}")
  private String endpoint;

  @Value("${auth.api-key}")
  private String apiKey;

  private final RestTemplate restTemplate;

  private final Clock clock;
  private PublicKeyStore cachedKey;

  public synchronized PublicKeyStore getPublicKey() {
    if (cachedKey == null || cachedKey.getExpiresAt().isBefore(LocalDateTime.now(clock))) {
      cachedKey = fetchFromExternalService();
    }
    return cachedKey;
  }

  private PublicKeyStore fetchFromExternalService() {
    HttpHeaders headers = new HttpHeaders();
    headers.set("X-Auth-Key", apiKey);
    headers.set("X-Forwarded-For", "127.0.0.1");
    HttpEntity<Void> entity = new HttpEntity<>(headers);

    ResponseEntity<PublicKeyStore> response =
        restTemplate.exchange(authBaseUrl + endpoint, HttpMethod.GET, entity, PublicKeyStore.class);

    if (Objects.isNull(response.getBody())) {
      log.warn("No response.");
      return null;
    }

    if (Objects.isNull(response.getBody().getKeyId()) || response.getBody().getKeyId().isEmpty()) {
      log.warn("No public key found.");
      return null;
    }
    if (Objects.isNull(response.getBody().getAlgorithm())
        || response.getBody().getAlgorithm().isEmpty()) {
      log.warn("No algorithm found.");
      return null;
    }
    if (Objects.isNull(response.getBody().getIssuedAt())
        || response.getBody().getIssuedAt().isAfter(LocalDateTime.now(clock))) {
      log.warn("Time of public key issue is invalid.");
      return null;
    }
    if (Objects.isNull(response.getBody().getExpiresAt())
        || response.getBody().getExpiresAt().isBefore(LocalDateTime.now(clock))) {
      log.warn("Time of public key expiration date is invalid.");
      return null;
    }

    return new PublicKeyStore(
        response.getBody().getPublicKey(),
        response.getBody().getKeyId(),
        response.getBody().getAlgorithm(),
        response.getBody().getExpiresAt(),
        response.getBody().getIssuedAt());
  }
}
