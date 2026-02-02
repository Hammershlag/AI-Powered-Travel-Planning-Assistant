package com.travelaide.config.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class PublicKeyStoreTest {

  @Test
  void constructor_shouldCreateInstance_withAllArguments() {
    // Given
    String publicKey = "testPublicKey";
    String keyId = "key123";
    String algorithm = "RS256";
    LocalDateTime expiresAt = LocalDateTime.of(2024, 12, 31, 23, 59);
    LocalDateTime issuedAt = LocalDateTime.of(2024, 1, 1, 0, 0);

    // When
    PublicKeyStore store = new PublicKeyStore(publicKey, keyId, algorithm, expiresAt, issuedAt);

    // Then
    assertThat(store.getPublicKey()).isEqualTo(publicKey);
    assertThat(store.getKeyId()).isEqualTo(keyId);
    assertThat(store.getAlgorithm()).isEqualTo(algorithm);
    assertThat(store.getExpiresAt()).isEqualTo(expiresAt);
    assertThat(store.getIssuedAt()).isEqualTo(issuedAt);
  }

  @Test
  void constructor_shouldCreateInstance_withNoArguments() {
    // When
    PublicKeyStore store = new PublicKeyStore();

    // Then
    assertThat(store.getPublicKey()).isNull();
    assertThat(store.getKeyId()).isNull();
    assertThat(store.getAlgorithm()).isNull();
    assertThat(store.getExpiresAt()).isNull();
    assertThat(store.getIssuedAt()).isNull();
  }

  @Test
  void setPublicKey_shouldSetValue() {
    // Given
    PublicKeyStore store = new PublicKeyStore();
    String publicKey = "newPublicKey";

    // When
    store.setPublicKey(publicKey);

    // Then
    assertThat(store.getPublicKey()).isEqualTo(publicKey);
  }

  @Test
  void setKeyId_shouldSetValue() {
    // Given
    PublicKeyStore store = new PublicKeyStore();
    String keyId = "newKeyId";

    // When
    store.setKeyId(keyId);

    // Then
    assertThat(store.getKeyId()).isEqualTo(keyId);
  }

  @Test
  void setAlgorithm_shouldSetValue() {
    // Given
    PublicKeyStore store = new PublicKeyStore();
    String algorithm = "ES256";

    // When
    store.setAlgorithm(algorithm);

    // Then
    assertThat(store.getAlgorithm()).isEqualTo(algorithm);
  }

  @Test
  void setExpiresAt_shouldSetValue() {
    // Given
    PublicKeyStore store = new PublicKeyStore();
    LocalDateTime expiresAt = LocalDateTime.of(2025, 6, 15, 12, 30);

    // When
    store.setExpiresAt(expiresAt);

    // Then
    assertThat(store.getExpiresAt()).isEqualTo(expiresAt);
  }

  @Test
  void setIssuedAt_shouldSetValue() {
    // Given
    PublicKeyStore store = new PublicKeyStore();
    LocalDateTime issuedAt = LocalDateTime.of(2024, 6, 15, 12, 30);

    // When
    store.setIssuedAt(issuedAt);

    // Then
    assertThat(store.getIssuedAt()).isEqualTo(issuedAt);
  }

  @Test
  void gettersAndSetters_shouldWorkCorrectly_forAllFields() {
    // Given
    PublicKeyStore store = new PublicKeyStore();

    // When
    store.setPublicKey("pk123");
    store.setKeyId("keyId456");
    store.setAlgorithm("RS512");
    LocalDateTime expires = LocalDateTime.now().plusDays(7);
    LocalDateTime issued = LocalDateTime.now();
    store.setExpiresAt(expires);
    store.setIssuedAt(issued);

    // Then
    assertThat(store.getPublicKey()).isEqualTo("pk123");
    assertThat(store.getKeyId()).isEqualTo("keyId456");
    assertThat(store.getAlgorithm()).isEqualTo("RS512");
    assertThat(store.getExpiresAt()).isEqualTo(expires);
    assertThat(store.getIssuedAt()).isEqualTo(issued);
  }

  @Test
  void publicKey_canBeSetToNull() {
    // Given
    PublicKeyStore store =
        new PublicKeyStore(
            "initialKey", "keyId", "RS256", LocalDateTime.now(), LocalDateTime.now());

    // When
    store.setPublicKey(null);

    // Then
    assertThat(store.getPublicKey()).isNull();
  }

  @Test
  void keyId_canBeSetToEmptyString() {
    // Given
    PublicKeyStore store = new PublicKeyStore();

    // When
    store.setKeyId("");

    // Then
    assertThat(store.getKeyId()).isEmpty();
  }

  @Test
  void algorithm_canBeChanged() {
    // Given
    PublicKeyStore store =
        new PublicKeyStore("key", "id", "RS256", LocalDateTime.now(), LocalDateTime.now());

    // When
    store.setAlgorithm("ES384");

    // Then
    assertThat(store.getAlgorithm()).isEqualTo("ES384");
  }

  @Test
  void timestamps_canBeModified() {
    // Given
    LocalDateTime initialIssued = LocalDateTime.of(2024, 1, 1, 0, 0);
    LocalDateTime initialExpires = LocalDateTime.of(2024, 12, 31, 23, 59);
    PublicKeyStore store = new PublicKeyStore("key", "id", "RS256", initialExpires, initialIssued);

    // When
    LocalDateTime newIssued = LocalDateTime.of(2024, 6, 1, 10, 0);
    LocalDateTime newExpires = LocalDateTime.of(2025, 6, 1, 10, 0);
    store.setIssuedAt(newIssued);
    store.setExpiresAt(newExpires);

    // Then
    assertThat(store.getIssuedAt()).isEqualTo(newIssued);
    assertThat(store.getExpiresAt()).isEqualTo(newExpires);
  }

  @Test
  void constructor_shouldAcceptNullValues() {
    // When
    PublicKeyStore store = new PublicKeyStore(null, null, null, null, null);

    // Then
    assertThat(store.getPublicKey()).isNull();
    assertThat(store.getKeyId()).isNull();
    assertThat(store.getAlgorithm()).isNull();
    assertThat(store.getExpiresAt()).isNull();
    assertThat(store.getIssuedAt()).isNull();
  }

  @Test
  void multipleInstances_shouldBeIndependent() {
    // Given
    LocalDateTime now = LocalDateTime.now();
    PublicKeyStore store1 = new PublicKeyStore("key1", "id1", "RS256", now.plusHours(1), now);
    PublicKeyStore store2 = new PublicKeyStore("key2", "id2", "ES256", now.plusHours(2), now);

    // When
    store1.setPublicKey("modifiedKey1");

    // Then
    assertThat(store1.getPublicKey()).isEqualTo("modifiedKey1");
    assertThat(store2.getPublicKey()).isEqualTo("key2");
    assertThat(store1.getKeyId()).isEqualTo("id1");
    assertThat(store2.getKeyId()).isEqualTo("id2");
  }

  @Test
  void timestamps_shouldPreserveNanosecondPrecision() {
    // Given
    LocalDateTime preciseTime = LocalDateTime.of(2024, 6, 15, 14, 30, 45, 123456789);
    PublicKeyStore store = new PublicKeyStore();

    // When
    store.setIssuedAt(preciseTime);

    // Then
    assertThat(store.getIssuedAt()).isEqualTo(preciseTime);
    assertThat(store.getIssuedAt().getNano()).isEqualTo(123456789);
  }

  @Test
  void allFields_canBeSetToNull() {
    // Given
    LocalDateTime now = LocalDateTime.now();
    PublicKeyStore store = new PublicKeyStore("key", "id", "RS256", now.plusHours(1), now);

    // When
    store.setPublicKey(null);
    store.setKeyId(null);
    store.setAlgorithm(null);
    store.setExpiresAt(null);
    store.setIssuedAt(null);

    // Then
    assertThat(store.getPublicKey()).isNull();
    assertThat(store.getKeyId()).isNull();
    assertThat(store.getAlgorithm()).isNull();
    assertThat(store.getExpiresAt()).isNull();
    assertThat(store.getIssuedAt()).isNull();
  }
}
