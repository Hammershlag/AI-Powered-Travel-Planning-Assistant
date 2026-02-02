package com.travelaide.config.jwt;

import com.travelaide.auth.publickey.JwkKey;
import com.travelaide.auth.publickey.JwksResponse;
import com.travelaide.exceptions.exceptions.JwtTokenException;
import com.travelaide.user.User;
import com.travelaide.user.UserService;
import com.travelaide.user.role.Role;
import com.travelaide.utils.DateConverter;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtTokenProvider {

  private final UserService userService;

  @Value("${JWT_EXPIRATION}")
  private long jwtExpirationDate;

  @Value("${JWT_REFRESH_EXPIRATION}")
  private long jwtRefreshExpirationDate;

  @Value("${app.jwt.key-rotation-days:30}")
  private int keyRotationDays;

  private KeyPair currentKeyPair;
  @Getter private String currentKeyId;
  private LocalDateTime keyCreatedAt;
  private final Clock clock;
  private final DateConverter dateConverter;

  private static final SignatureAlgorithm SIGNATURE_ALGORITHM = SignatureAlgorithm.RS256;

  @PostConstruct
  public void init() {
    generateNewKeyPair();
  }

  @SneakyThrows
  public String generateAccessToken(String email, Set<Role> roles) {
    return generateToken(email, jwtExpirationDate, roles);
  }

  @SneakyThrows
  public String generateRefreshToken(String email) {
    return generateToken(email, jwtRefreshExpirationDate, Collections.emptySet());
  }

  @SneakyThrows
  private String generateToken(String email, long expiration, Set<Role> roles) {
    Date currentDate = dateConverter.toDate(LocalDateTime.now(clock));
    Date expireDate = new Date(currentDate.getTime() + expiration);
    User user = userService.getUser(email);

    if (shouldRotateKey()) {
      rotateKey();
    }

    var currRoles = roles.stream().map(Role::getName).toList();

    return Jwts.builder()
        .setSubject(email)
        .claim("name", user.getFirstName())
        .claim("lang", user.getLanguage())
        .claim("roles", currRoles)
        .claim("id", user.getUserId())
        .setIssuedAt(currentDate)
        .setExpiration(expireDate)
        .setIssuer("your-auth-server")
        .setHeaderParam("kid", currentKeyId)
        .signWith(currentKeyPair.getPrivate(), SIGNATURE_ALGORITHM)
        .compact();
  }

  public String getEmail(String token) {
    return Jwts.parser()
        .verifyWith(currentKeyPair.getPublic())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
  }

  @SuppressWarnings("unchecked")
  public List<String> getRoles(String token) {
    return Jwts.parser()
        .verifyWith(currentKeyPair.getPublic())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .get("roles", List.class);
  }

  public boolean validateToken(String token) throws JwtTokenException {
    try {
      Jwts.parser().verifyWith(currentKeyPair.getPublic()).build().parseSignedClaims(token);
      return true;
    } catch (Exception e) {
      log.error("JWT validation failed", e);
      throw new JwtTokenException("Invalid token");
    }
  }

  public String getCurrentPublicKey() {
    if (shouldRotateKey()) {
      rotateKey();
    }

    byte[] publicKeyBytes = currentKeyPair.getPublic().getEncoded();
    return Base64.getEncoder().encodeToString(publicKeyBytes);
  }

  public String getCurrentAlgorithm() {
    return SIGNATURE_ALGORITHM.getValue();
  }

  public LocalDateTime getKeyExpirationTime() {
    return keyCreatedAt.plusDays(keyRotationDays);
  }

  public JwksResponse getJwks() {
    return JwksResponse.builder()
        .keys(
            Collections.singletonList(
                JwkKey.builder()
                    .kty("RSA")
                    .kid(currentKeyId)
                    .use("sig")
                    .alg(SIGNATURE_ALGORITHM.getValue())
                    .n(getPublicKeyModulus())
                    .e(getPublicKeyExponent())
                    .build()))
        .build();
  }

  private void generateNewKeyPair() {
    try {
      KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
      keyGen.initialize(2048);
      this.currentKeyPair = keyGen.generateKeyPair();
      this.currentKeyId = UUID.randomUUID().toString();
      this.keyCreatedAt = LocalDateTime.now(clock);

      log.info("Generated new JWT key pair with ID: {}", currentKeyId);
    } catch (Exception e) {
      throw new RuntimeException("Failed to generate key pair", e);
    }
  }

  private boolean shouldRotateKey() {
    return keyCreatedAt.plusDays(keyRotationDays).isBefore(LocalDateTime.now(clock));
  }

  private void rotateKey() {
    String oldKeyId = currentKeyId;
    generateNewKeyPair();
    log.info("Rotated JWT keys. Old key ID: {}, New key ID: {}", oldKeyId, currentKeyId);
  }

  private String getPublicKeyModulus() {
    try {
      RSAPublicKey rsaPublicKey = (RSAPublicKey) currentKeyPair.getPublic();
      byte[] modulusBytes = rsaPublicKey.getModulus().toByteArray();

      if (modulusBytes[0] == 0) {
        byte[] tmp = new byte[modulusBytes.length - 1];
        System.arraycopy(modulusBytes, 1, tmp, 0, tmp.length);
        modulusBytes = tmp;
      }

      return Base64.getUrlEncoder().withoutPadding().encodeToString(modulusBytes);
    } catch (Exception e) {
      throw new RuntimeException("Failed to get public key modulus", e);
    }
  }

  private String getPublicKeyExponent() {
    try {
      RSAPublicKey rsaPublicKey = (RSAPublicKey) currentKeyPair.getPublic();
      return Base64.getUrlEncoder()
          .withoutPadding()
          .encodeToString(rsaPublicKey.getPublicExponent().toByteArray());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get public key exponent", e);
    }
  }
}
