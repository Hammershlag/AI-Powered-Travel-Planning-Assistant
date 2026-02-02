package com.travelaide.config.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class JwtVerificationServiceTest {

  @Mock private RestTemplate restTemplate;

  @Mock private Clock clock;

  @InjectMocks private JwtVerificationService jwtVerificationService;

  @Captor private ArgumentCaptor<HttpEntity<Void>> httpEntityCaptor;

  private static final String AUTH_BASE_URL = "http://auth-service.com";
  private static final String ENDPOINT = "/api/public-key";
  private static final String API_KEY = "test-api-key";
  private final LocalDateTime NOW = LocalDateTime.of(2024, 1, 15, 10, 0);

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(jwtVerificationService, "authBaseUrl", AUTH_BASE_URL);
    ReflectionTestUtils.setField(jwtVerificationService, "endpoint", ENDPOINT);
    ReflectionTestUtils.setField(jwtVerificationService, "apiKey", API_KEY);
    ReflectionTestUtils.setField(jwtVerificationService, "cachedKey", null);

    // Setup fixed clock
    ZonedDateTime zonedDateTime = NOW.atZone(ZoneId.systemDefault());
    lenient().when(clock.instant()).thenReturn(zonedDateTime.toInstant());
    lenient().when(clock.getZone()).thenReturn(ZoneId.systemDefault());
  }

  @Test
  void getPublicKey_shouldFetchFromExternalService_whenCacheIsEmpty() {
    // Given
    PublicKeyStore expectedKey = createValidPublicKeyStore();
    when(restTemplate.exchange(
            eq(AUTH_BASE_URL + ENDPOINT),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(expectedKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getPublicKey()).isEqualTo("testPublicKey");
    assertThat(result.getKeyId()).isEqualTo("key123");
    assertThat(result.getAlgorithm()).isEqualTo("RS256");
    verify(restTemplate, times(1)).exchange(anyString(), any(), any(), eq(PublicKeyStore.class));
  }

  @Test
  void getPublicKey_shouldReturnCachedKey_whenCacheIsValid() {
    // Given
    PublicKeyStore cachedKey = createValidPublicKeyStore();
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(cachedKey));

    // First call to populate cache
    jwtVerificationService.getPublicKey();

    // When - second call should use cache
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getPublicKey()).isEqualTo("testPublicKey");
    verify(restTemplate, times(1)).exchange(anyString(), any(), any(), eq(PublicKeyStore.class));
  }

  @Test
  void getPublicKey_shouldRefetchKey_whenCacheIsExpired() {
    // Given
    PublicKeyStore expiredKey =
        new PublicKeyStore(
            "oldKey",
            "key123",
            "RS256",
            NOW.minusHours(1), // Expired
            NOW.minusHours(2));
    PublicKeyStore newKey = createValidPublicKeyStore();

    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(expiredKey))
        .thenReturn(ResponseEntity.ok(newKey));

    // First call with expired key
    PublicKeyStore firstResult = jwtVerificationService.getPublicKey();
    assertThat(firstResult).isNull(); // Expired key returns null

    // When - second call should refetch
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getPublicKey()).isEqualTo("testPublicKey");
    verify(restTemplate, times(2)).exchange(anyString(), any(), any(), eq(PublicKeyStore.class));
  }

  @Test
  void getPublicKey_shouldSetCorrectHeaders() {
    // Given
    PublicKeyStore expectedKey = createValidPublicKeyStore();
    when(restTemplate.exchange(anyString(), any(), any(HttpEntity.class), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(expectedKey));

    // When
    jwtVerificationService.getPublicKey();

    // Then
    verify(restTemplate)
        .exchange(
            eq(AUTH_BASE_URL + ENDPOINT),
            eq(HttpMethod.GET),
            httpEntityCaptor.capture(),
            eq(PublicKeyStore.class));

    HttpHeaders headers = httpEntityCaptor.getValue().getHeaders();
    assertThat(headers.get("X-Auth-Key")).containsExactly(API_KEY);
    assertThat(headers.get("X-Forwarded-For")).containsExactly("127.0.0.1");
  }

  @Test
  void getPublicKey_shouldReturnNull_whenResponseBodyIsNull() {
    // Given
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(null));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenKeyIdIsNull() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey",
            null, // Invalid keyId
            "RS256",
            NOW.plusHours(1),
            NOW.minusMinutes(5));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenKeyIdIsEmpty() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey",
            "", // Empty keyId
            "RS256",
            NOW.plusHours(1),
            NOW.minusMinutes(5));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenAlgorithmIsNull() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey",
            "key123",
            null, // Invalid algorithm
            NOW.plusHours(1),
            NOW.minusMinutes(5));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenAlgorithmIsEmpty() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey",
            "key123",
            "", // Empty algorithm
            NOW.plusHours(1),
            NOW.minusMinutes(5));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenIssuedAtIsNull() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey", "key123", "RS256", NOW.plusHours(1), null // Invalid issuedAt
            );
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenIssuedAtIsInFuture() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey", "key123", "RS256", NOW.plusHours(2), NOW.plusHours(1) // IssuedAt in future
            );
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenExpiresAtIsNull() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey",
            "key123",
            "RS256",
            null, // Invalid expiresAt
            NOW.minusMinutes(5));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnNull_whenExpiresAtIsInPast() {
    // Given
    PublicKeyStore invalidKey =
        new PublicKeyStore(
            "testKey",
            "key123",
            "RS256",
            NOW.minusHours(1), // ExpiresAt in past
            NOW.minusHours(2));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(invalidKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNull();
  }

  @Test
  void getPublicKey_shouldReturnKey_whenExpiresAtEqualsNow() {
    // Given - key that expires exactly now (still valid since isBefore returns false)
    PublicKeyStore validKey =
        new PublicKeyStore(
            "testKey",
            "key123",
            "RS256",
            NOW, // ExpiresAt equals now (considered valid)
            NOW.minusHours(1));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(validKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getKeyId()).isEqualTo("key123");
  }

  @Test
  void getPublicKey_shouldReturnKey_whenIssuedAtEqualsNow() {
    // Given - key issued exactly now (valid)
    PublicKeyStore validKey =
        new PublicKeyStore(
            "testKey", "key123", "RS256", NOW.plusHours(1), NOW // IssuedAt equals now (valid)
            );
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(validKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getKeyId()).isEqualTo("key123");
  }

  @Test
  void getPublicKey_shouldCacheNullResult_whenFetchReturnsNull() {
    // Given
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(null));

    // When
    PublicKeyStore firstCall = jwtVerificationService.getPublicKey();
    PublicKeyStore secondCall = jwtVerificationService.getPublicKey();

    // Then
    assertThat(firstCall).isNull();
    assertThat(secondCall).isNull();
    // Should call twice because null is cached and fails the cache check
    verify(restTemplate, times(2)).exchange(anyString(), any(), any(), eq(PublicKeyStore.class));
  }

  @Test
  void getPublicKey_shouldHandleMultipleCalls_withValidCache() {
    // Given
    PublicKeyStore validKey = createValidPublicKeyStore();
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(validKey));

    // When - multiple calls
    PublicKeyStore result1 = jwtVerificationService.getPublicKey();
    PublicKeyStore result2 = jwtVerificationService.getPublicKey();
    PublicKeyStore result3 = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result1).isNotNull();
    assertThat(result2).isNotNull();
    assertThat(result3).isNotNull();
    assertThat(result1.getKeyId()).isEqualTo("key123");
    assertThat(result2.getKeyId()).isEqualTo("key123");
    assertThat(result3.getKeyId()).isEqualTo("key123");
    // Should only fetch once
    verify(restTemplate, times(1)).exchange(anyString(), any(), any(), eq(PublicKeyStore.class));
  }

  @Test
  void getPublicKey_shouldConstructUrl_correctly() {
    // Given
    PublicKeyStore validKey = createValidPublicKeyStore();
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(validKey));

    // When
    jwtVerificationService.getPublicKey();

    // Then
    verify(restTemplate)
        .exchange(
            eq("http://auth-service.com/api/public-key"),
            eq(HttpMethod.GET),
            any(),
            eq(PublicKeyStore.class));
  }

  @Test
  void getPublicKey_shouldReturnNewInstance_notSameObjectFromResponse() {
    // Given
    PublicKeyStore responseKey = createValidPublicKeyStore();
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(responseKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNotSameAs(responseKey);
    assertThat(result.getPublicKey()).isEqualTo(responseKey.getPublicKey());
    assertThat(result.getKeyId()).isEqualTo(responseKey.getKeyId());
  }

  @Test
  void getPublicKey_shouldValidateAllFields_beforeReturning() {
    // Given - all fields valid
    PublicKeyStore validKey =
        new PublicKeyStore("pk12345", "keyId789", "ES384", NOW.plusDays(1), NOW.minusMinutes(30));
    when(restTemplate.exchange(anyString(), any(), any(), eq(PublicKeyStore.class)))
        .thenReturn(ResponseEntity.ok(validKey));

    // When
    PublicKeyStore result = jwtVerificationService.getPublicKey();

    // Then
    assertThat(result).isNotNull();
    assertThat(result.getPublicKey()).isEqualTo("pk12345");
    assertThat(result.getKeyId()).isEqualTo("keyId789");
    assertThat(result.getAlgorithm()).isEqualTo("ES384");
    assertThat(result.getExpiresAt()).isEqualTo(NOW.plusDays(1));
    assertThat(result.getIssuedAt()).isEqualTo(NOW.minusMinutes(30));
  }

  private PublicKeyStore createValidPublicKeyStore() {
    return new PublicKeyStore(
        "testPublicKey", "key123", "RS256", NOW.plusHours(1), NOW.minusMinutes(5));
  }
}
