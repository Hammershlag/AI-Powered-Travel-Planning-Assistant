package com.travelaide.cookie;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = CookieConfig.class)
@EnableConfigurationProperties(CookieConfig.class)
@TestPropertySource(
    properties = {
      "app.cookie.domain=.example.com",
      "app.cookie.path=/api",
      "app.cookie.secure=true",
      "app.cookie.http-only=true",
      "app.cookie.same-site=Strict",
      "app.cookie.max-age.access-token=3600",
      "app.cookie.max-age.refresh-token=86400"
    })
class CookieConfigTest {

  @Autowired private CookieConfig cookieConfig;

  @Test
  void shouldLoadAllConfigurationProperties() {
    // Then
    assertThat(cookieConfig).isNotNull();
    assertThat(cookieConfig.getDomain()).isEqualTo(".example.com");
    assertThat(cookieConfig.getPath()).isEqualTo("/api");
    assertThat(cookieConfig.isSecure()).isTrue();
    assertThat(cookieConfig.isHttpOnly()).isTrue();
    assertThat(cookieConfig.getSameSite()).isEqualTo("Strict");
  }

  @Test
  void shouldLoadMaxAgeProperties() {
    // Then
    assertThat(cookieConfig.getMaxAge()).isNotNull();
    assertThat(cookieConfig.getMaxAge().getAccessToken()).isEqualTo(3600);
    assertThat(cookieConfig.getMaxAge().getRefreshToken()).isEqualTo(86400);
  }
}

@SpringBootTest(classes = CookieConfig.class)
@EnableConfigurationProperties(CookieConfig.class)
@TestPropertySource(
    properties = {
      "app.cookie.domain=localhost",
      "app.cookie.path=/",
      "app.cookie.secure=false",
      "app.cookie.http-only=false",
      "app.cookie.same-site=Lax",
      "app.cookie.max-age.access-token=1800",
      "app.cookie.max-age.refresh-token=604800"
    })
class CookieConfigAlternativeValuesTest {

  @Autowired private CookieConfig cookieConfig;

  @Test
  void shouldLoadAlternativeConfigurationValues() {
    // Then
    assertThat(cookieConfig.getDomain()).isEqualTo("localhost");
    assertThat(cookieConfig.getPath()).isEqualTo("/");
    assertThat(cookieConfig.isSecure()).isFalse();
    assertThat(cookieConfig.isHttpOnly()).isFalse();
    assertThat(cookieConfig.getSameSite()).isEqualTo("Lax");
    assertThat(cookieConfig.getMaxAge().getAccessToken()).isEqualTo(1800);
    assertThat(cookieConfig.getMaxAge().getRefreshToken()).isEqualTo(604800);
  }
}

@SpringBootTest(classes = CookieConfig.class)
@EnableConfigurationProperties(CookieConfig.class)
@TestPropertySource(properties = {"app.cookie.same-site=None"})
class CookieConfigDefaultValuesTest {

  @Autowired private CookieConfig cookieConfig;

  @Test
  void shouldUseDefaultValuesWhenPropertiesNotSet() {
    // Then
    assertThat(cookieConfig).isNotNull();
    assertThat(cookieConfig.getDomain()).isNull();
    assertThat(cookieConfig.getPath()).isNull();
    assertThat(cookieConfig.isSecure()).isFalse(); // default boolean value
    assertThat(cookieConfig.isHttpOnly()).isFalse(); // default boolean value
    assertThat(cookieConfig.getSameSite()).isEqualTo("None");
  }

  @Test
  void shouldInitializeMaxAgeObjectByDefault() {
    // Then
    assertThat(cookieConfig.getMaxAge()).isNotNull();
    assertThat(cookieConfig.getMaxAge().getAccessToken()).isZero();
    assertThat(cookieConfig.getMaxAge().getRefreshToken()).isZero();
  }
}

class CookieConfigUnitTest {

  @Test
  void shouldSetAndGetDomain() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setDomain("test.com");

    // Then
    assertThat(config.getDomain()).isEqualTo("test.com");
  }

  @Test
  void shouldSetAndGetPath() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setPath("/test");

    // Then
    assertThat(config.getPath()).isEqualTo("/test");
  }

  @Test
  void shouldSetAndGetSecure() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setSecure(true);

    // Then
    assertThat(config.isSecure()).isTrue();
  }

  @Test
  void shouldSetAndGetHttpOnly() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setHttpOnly(true);

    // Then
    assertThat(config.isHttpOnly()).isTrue();
  }

  @Test
  void shouldSetAndGetSameSite() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setSameSite("Strict");

    // Then
    assertThat(config.getSameSite()).isEqualTo("Strict");
  }

  @Test
  void shouldInitializeMaxAgeByDefault() {
    // Given
    CookieConfig config = new CookieConfig();

    // Then
    assertThat(config.getMaxAge()).isNotNull();
  }

  @Test
  void shouldSetAndGetMaxAge() {
    // Given
    CookieConfig config = new CookieConfig();
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();
    maxAge.setAccessToken(7200);
    maxAge.setRefreshToken(172800);

    // When
    config.setMaxAge(maxAge);

    // Then
    assertThat(config.getMaxAge()).isEqualTo(maxAge);
    assertThat(config.getMaxAge().getAccessToken()).isEqualTo(7200);
    assertThat(config.getMaxAge().getRefreshToken()).isEqualTo(172800);
  }

  @Test
  void shouldHandleNullDomain() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setDomain(null);

    // Then
    assertThat(config.getDomain()).isNull();
  }

  @Test
  void shouldHandleEmptyDomain() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setDomain("");

    // Then
    assertThat(config.getDomain()).isEmpty();
  }

  @Test
  void shouldHandleNullPath() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setPath(null);

    // Then
    assertThat(config.getPath()).isNull();
  }

  @Test
  void shouldHandleEmptyPath() {
    // Given
    CookieConfig config = new CookieConfig();

    // When
    config.setPath("");

    // Then
    assertThat(config.getPath()).isEmpty();
  }

  @Test
  void shouldToggleSecureFlag() {
    // Given
    CookieConfig config = new CookieConfig();

    // When & Then
    config.setSecure(true);
    assertThat(config.isSecure()).isTrue();

    config.setSecure(false);
    assertThat(config.isSecure()).isFalse();
  }

  @Test
  void shouldToggleHttpOnlyFlag() {
    // Given
    CookieConfig config = new CookieConfig();

    // When & Then
    config.setHttpOnly(true);
    assertThat(config.isHttpOnly()).isTrue();

    config.setHttpOnly(false);
    assertThat(config.isHttpOnly()).isFalse();
  }
}

class MaxAgeUnitTest {

  @Test
  void shouldSetAndGetAccessToken() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // When
    maxAge.setAccessToken(3600);

    // Then
    assertThat(maxAge.getAccessToken()).isEqualTo(3600);
  }

  @Test
  void shouldSetAndGetRefreshToken() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // When
    maxAge.setRefreshToken(86400);

    // Then
    assertThat(maxAge.getRefreshToken()).isEqualTo(86400);
  }

  @Test
  void shouldDefaultToZeroForAccessToken() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // Then
    assertThat(maxAge.getAccessToken()).isZero();
  }

  @Test
  void shouldDefaultToZeroForRefreshToken() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // Then
    assertThat(maxAge.getRefreshToken()).isZero();
  }

  @Test
  void shouldHandleNegativeAccessToken() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // When
    maxAge.setAccessToken(-1);

    // Then
    assertThat(maxAge.getAccessToken()).isEqualTo(-1);
  }

  @Test
  void shouldHandleNegativeRefreshToken() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // When
    maxAge.setRefreshToken(-1);

    // Then
    assertThat(maxAge.getRefreshToken()).isEqualTo(-1);
  }

  @Test
  void shouldHandleLargeValues() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // When
    maxAge.setAccessToken(Integer.MAX_VALUE);
    maxAge.setRefreshToken(Integer.MAX_VALUE);

    // Then
    assertThat(maxAge.getAccessToken()).isEqualTo(Integer.MAX_VALUE);
    assertThat(maxAge.getRefreshToken()).isEqualTo(Integer.MAX_VALUE);
  }

  @Test
  void shouldAllowIndependentModification() {
    // Given
    CookieConfig.MaxAge maxAge = new CookieConfig.MaxAge();

    // When
    maxAge.setAccessToken(1000);
    maxAge.setRefreshToken(2000);

    // Then
    assertThat(maxAge.getAccessToken()).isEqualTo(1000);
    assertThat(maxAge.getRefreshToken()).isEqualTo(2000);

    // When
    maxAge.setAccessToken(3000);

    // Then
    assertThat(maxAge.getAccessToken()).isEqualTo(3000);
    assertThat(maxAge.getRefreshToken()).isEqualTo(2000); // unchanged
  }
}
