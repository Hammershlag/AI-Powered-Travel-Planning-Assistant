package com.travelaide.config.jwt;

import com.travelaide.exceptions.exceptions.JwtTokenException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

  private final JwtVerificationService jwtVerificationService;
  private final KeyAlgorithmFactory keyAlgorithmFactory;

  private PublicKey getPublicKey() {
    try {
      PublicKeyStore publicKeyStore = jwtVerificationService.getPublicKey();
      if (publicKeyStore == null || publicKeyStore.getPublicKey() == null) {
        throw new JwtTokenException("Public key is not available");
      }
      byte[] decoded = Base64.getDecoder().decode(publicKeyStore.getPublicKey());
      X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
      String keyAlgorithm =
          keyAlgorithmFactory.getKeyFactoryAlgorithm(publicKeyStore.getAlgorithm());
      KeyFactory kf = KeyFactory.getInstance(keyAlgorithm);
      return kf.generatePublic(keySpec);
    } catch (Exception e) {
      throw new RuntimeException("Failed to load public key", e);
    }
  }

  public String getUserId(String token) {
    return Jwts.parser()
        .verifyWith(getPublicKey())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .get("id", String.class);
  }

  public String getEmail(String token) {

    return Jwts.parser()
        .verifyWith(getPublicKey())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
  }

  @SuppressWarnings("unchecked")
  public List<String> getRoles(String token) {
    return Jwts.parser()
        .verifyWith(getPublicKey())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .get("roles", List.class);
  }

  public String getName(String token) {
    return Jwts.parser()
        .verifyWith(getPublicKey())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .get("name", String.class);
  }

  public String getLanguage(String token) {
    return Jwts.parser()
        .verifyWith(getPublicKey())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .get("lang", String.class);
  }

  public boolean validateToken(String token) throws JwtTokenException {
    try {
      Jwts.parser().verifyWith(getPublicKey()).build().parse(token);
    } catch (Exception e) {
      throw new JwtTokenException("Invalid token");
    }

    return true;
  }
}
