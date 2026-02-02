package com.travelaide.auth.publickey;

import com.travelaide.config.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class PublicKeyController {
  private final JwtTokenProvider jwtTokenProvider;
  private final Clock clock;

  @GetMapping("/public-key")
  @PreAuthorize("@servicePermissionEvaluator.isService()")
  public ResponseEntity<PublicKeyResponse> getPublicKey() {

    PublicKeyResponse response =
        PublicKeyResponse.builder()
            .publicKey(jwtTokenProvider.getCurrentPublicKey())
            .keyId(jwtTokenProvider.getCurrentKeyId())
            .algorithm(jwtTokenProvider.getCurrentAlgorithm())
            .expiresAt(jwtTokenProvider.getKeyExpirationTime())
            .issuedAt(LocalDateTime.now(clock))
            .build();

    return ResponseEntity.ok(response);
  }

  @GetMapping("/jwks")
  @PreAuthorize("@servicePermissionEvaluator.isService()")
  public ResponseEntity<JwksResponse> getJwks() {
    return ResponseEntity.ok(jwtTokenProvider.getJwks());
  }
}
