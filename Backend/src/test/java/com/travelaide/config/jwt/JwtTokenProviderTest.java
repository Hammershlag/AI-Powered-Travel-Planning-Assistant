package com.travelaide.config.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.travelaide.exceptions.exceptions.JwtTokenException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

  @Mock private JwtVerificationService jwtVerificationService;

  @Mock private KeyAlgorithmFactory keyAlgorithmFactory;

  @InjectMocks private JwtTokenProvider jwtTokenProvider;

  private PublicKey publicKey;
  private PrivateKey privateKey;
  private String validToken;

  @BeforeEach
  void setUp() throws Exception {
    // Generate RSA key pair for testing
    KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
    keyPairGenerator.initialize(2048);
    KeyPair keyPair = keyPairGenerator.generateKeyPair();
    publicKey = keyPair.getPublic();
    privateKey = keyPair.getPrivate();

    // Create a valid JWT token
    validToken =
        Jwts.builder()
            .claim("id", "user123")
            .subject("test@example.com")
            .claim("roles", List.of("USER", "ADMIN"))
            .claim("name", "Test User")
            .claim("lang", "en")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 3600000))
            .signWith(privateKey, SignatureAlgorithm.RS256)
            .compact();

    // Setup mocks
    String encodedPublicKey = Base64.getEncoder().encodeToString(publicKey.getEncoded());
    PublicKeyStore publicKeyStore =
        new PublicKeyStore(
            encodedPublicKey,
            "key123",
            "RS256",
            LocalDateTime.now().plusHours(1),
            LocalDateTime.now());

    when(jwtVerificationService.getPublicKey()).thenReturn(publicKeyStore);
    lenient().when(keyAlgorithmFactory.getKeyFactoryAlgorithm("RS256")).thenReturn("RSA");
  }

  @Test
  void getUserId_shouldReturnUserId_whenValidToken() {
    // When
    String userId = jwtTokenProvider.getUserId(validToken);

    // Then
    assertThat(userId).isEqualTo("user123");
  }

  @Test
  void getEmail_shouldReturnEmail_whenValidToken() {
    // When
    String email = jwtTokenProvider.getEmail(validToken);

    // Then
    assertThat(email).isEqualTo("test@example.com");
  }

  @Test
  void getRoles_shouldReturnRolesList_whenValidToken() {
    // When
    List<String> roles = jwtTokenProvider.getRoles(validToken);

    // Then
    assertThat(roles).hasSize(2).containsExactly("USER", "ADMIN");
  }

  @Test
  void getName_shouldReturnName_whenValidToken() {
    // When
    String name = jwtTokenProvider.getName(validToken);

    // Then
    assertThat(name).isEqualTo("Test User");
  }

  @Test
  void getLanguage_shouldReturnLanguage_whenValidToken() {
    // When
    String language = jwtTokenProvider.getLanguage(validToken);

    // Then
    assertThat(language).isEqualTo("en");
  }

  @SneakyThrows
  @Test
  void validateToken_shouldReturnTrue_whenValidToken() {
    // When
    boolean isValid = jwtTokenProvider.validateToken(validToken);

    // Then
    assertThat(isValid).isTrue();
  }

  @Test
  void validateToken_shouldThrowException_whenInvalidToken() {
    // Given
    String invalidToken = "invalid.token.here";

    // Then
    assertThatThrownBy(() -> jwtTokenProvider.validateToken(invalidToken))
        .isInstanceOf(JwtTokenException.class)
        .hasMessage("Invalid token");
  }

  @Test
  void getUserId_shouldThrowException_whenPublicKeyIsNull() {
    // Given
    when(jwtVerificationService.getPublicKey()).thenReturn(null);

    // Then
    assertThatThrownBy(() -> jwtTokenProvider.getUserId(validToken))
        .isInstanceOf(RuntimeException.class)
        .hasMessage("Failed to load public key")
        .hasCauseInstanceOf(JwtTokenException.class);
  }

  @Test
  void getEmail_shouldThrowException_whenPublicKeyStoreHasNullKey() {
    // Given
    PublicKeyStore emptyStore =
        new PublicKeyStore(
            null, "key123", "RS256", LocalDateTime.now().plusHours(1), LocalDateTime.now());
    when(jwtVerificationService.getPublicKey()).thenReturn(emptyStore);

    // Then
    assertThatThrownBy(() -> jwtTokenProvider.getEmail(validToken))
        .isInstanceOf(RuntimeException.class)
        .hasMessage("Failed to load public key")
        .hasCauseInstanceOf(JwtTokenException.class);
  }

  @Test
  void validateToken_shouldThrowException_whenTokenIsExpired() throws Exception {
    // Given - create an expired token
    String expiredToken =
        Jwts.builder()
            .claim("id", "user123")
            .subject("test@example.com")
            .issuedAt(new Date(System.currentTimeMillis() - 7200000))
            .expiration(new Date(System.currentTimeMillis() - 3600000))
            .signWith(privateKey, SignatureAlgorithm.RS256)
            .compact();

    // Then
    assertThatThrownBy(() -> jwtTokenProvider.validateToken(expiredToken))
        .isInstanceOf(JwtTokenException.class)
        .hasMessage("Invalid token");
  }

  @Test
  void getRoles_shouldReturnEmptyList_whenNoRolesInToken() throws Exception {
    // Given - token without roles
    String tokenWithoutRoles =
        Jwts.builder()
            .claim("id", "user123")
            .subject("test@example.com")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 3600000))
            .signWith(privateKey, SignatureAlgorithm.RS256)
            .compact();

    // When
    List<String> roles = jwtTokenProvider.getRoles(tokenWithoutRoles);

    // Then
    assertThat(roles).isNull();
  }
}
