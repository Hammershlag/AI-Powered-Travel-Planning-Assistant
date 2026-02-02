package com.travelaide.config.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class KeyAlgorithmFactoryTest {

  private KeyAlgorithmFactory keyAlgorithmFactory;

  @BeforeEach
  void setUp() {
    keyAlgorithmFactory = new KeyAlgorithmFactory();
  }

  @ParameterizedTest
  @ValueSource(strings = {"RS256", "RS384", "RS512"})
  void shouldReturnRSAForRSAlgorithms(String algorithm) {
    String result = keyAlgorithmFactory.getKeyFactoryAlgorithm(algorithm);

    assertThat(result).isEqualTo("RSA");
  }

  @ParameterizedTest
  @ValueSource(strings = {"ES256", "ES384", "ES512"})
  void shouldReturnECForESAlgorithms(String algorithm) {
    String result = keyAlgorithmFactory.getKeyFactoryAlgorithm(algorithm);

    assertThat(result).isEqualTo("EC");
  }

  @Test
  void shouldReturnRSAForRS256() {
    String result = keyAlgorithmFactory.getKeyFactoryAlgorithm("RS256");

    assertThat(result).isEqualTo("RSA");
  }

  @Test
  void shouldReturnECForES256() {
    String result = keyAlgorithmFactory.getKeyFactoryAlgorithm("ES256");

    assertThat(result).isEqualTo("EC");
  }

  @ParameterizedTest
  @ValueSource(strings = {"HS256", "PS256", "INVALID", "", "rs256", "es256"})
  void shouldThrowExceptionForUnsupportedAlgorithms(String algorithm) {
    assertThatThrownBy(() -> keyAlgorithmFactory.getKeyFactoryAlgorithm(algorithm))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Unsupported algorithm: " + algorithm);
  }

  @Test
  void shouldThrowExceptionForNullAlgorithm() {
    assertThatThrownBy(() -> keyAlgorithmFactory.getKeyFactoryAlgorithm(null))
        .isInstanceOf(NullPointerException.class);
  }
}
