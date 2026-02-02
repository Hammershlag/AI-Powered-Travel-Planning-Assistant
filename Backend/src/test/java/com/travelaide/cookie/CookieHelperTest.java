package com.travelaide.cookie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CookieHelperTest {

  @Mock private CookieConfig cookieConfig;

  @Mock private CookieConfig.MaxAge maxAge;

  @Mock private HttpServletRequest request;

  private CookieHelper cookieHelper;

  @BeforeEach
  void setUp() {
    lenient().when(cookieConfig.getMaxAge()).thenReturn(maxAge);
    lenient().when(maxAge.getAccessToken()).thenReturn(3600);
    lenient().when(maxAge.getRefreshToken()).thenReturn(86400);
    cookieHelper = new CookieHelper(cookieConfig);
  }

  // Tests for maxAge method (through reflection or by making it package-private)
  @Test
  void shouldReturnCorrectMaxAgeForAccessToken() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int result = (int) method.invoke(cookieHelper, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isEqualTo(3600);
  }

  @Test
  void shouldReturnCorrectMaxAgeForRefreshToken() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int result = (int) method.invoke(cookieHelper, CookieType.REFRESH_TOKEN);

    // Then
    assertThat(result).isEqualTo(86400);
  }

  @ParameterizedTest
  @EnumSource(CookieType.class)
  void shouldReturnValidMaxAgeForAllCookieTypes(CookieType type) throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int result = (int) method.invoke(cookieHelper, type);

    // Then
    assertThat(result).isGreaterThan(0);
  }

  @Test
  void shouldReturnDifferentMaxAgesForDifferentTokenTypes() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int accessTokenMaxAge = (int) method.invoke(cookieHelper, CookieType.ACCESS_TOKEN);
    int refreshTokenMaxAge = (int) method.invoke(cookieHelper, CookieType.REFRESH_TOKEN);

    // Then
    assertThat(accessTokenMaxAge).isNotEqualTo(refreshTokenMaxAge);
    assertThat(accessTokenMaxAge).isEqualTo(3600);
    assertThat(refreshTokenMaxAge).isEqualTo(86400);
  }

  @Test
  void shouldCallConfigMaxAgeForAccessToken() throws Exception {
    // Given
    when(maxAge.getAccessToken()).thenReturn(7200);
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int result = (int) method.invoke(cookieHelper, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isEqualTo(7200);
  }

  @Test
  void shouldCallConfigMaxAgeForRefreshToken() throws Exception {
    // Given
    when(maxAge.getRefreshToken()).thenReturn(172800);
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int result = (int) method.invoke(cookieHelper, CookieType.REFRESH_TOKEN);

    // Then
    assertThat(result).isEqualTo(172800);
  }

  @Test
  void shouldHandleZeroMaxAgeFromConfig() throws Exception {
    // Given
    when(maxAge.getAccessToken()).thenReturn(0);
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int result = (int) method.invoke(cookieHelper, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isEqualTo(0);
  }

  @Test
  void shouldHandleNegativeMaxAgeFromConfig() throws Exception {
    // Given
    when(maxAge.getRefreshToken()).thenReturn(-1);
    var method = CookieHelper.class.getDeclaredMethod("maxAge", CookieType.class);
    method.setAccessible(true);

    // When
    int result = (int) method.invoke(cookieHelper, CookieType.REFRESH_TOKEN);

    // Then
    assertThat(result).isEqualTo(-1);
  }

  // Tests for safeString method
  @Test
  void shouldReturnTrimmedInputWhenInputIsValid() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result = (String) method.invoke(cookieHelper, "  valid-input  ", "default");

    // Then
    assertThat(result).isEqualTo("valid-input");
  }

  @Test
  void shouldReturnDefaultValueWhenInputIsNull() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result = (String) method.invoke(cookieHelper, null, "  default-value  ");

    // Then
    assertThat(result).isEqualTo("default-value");
  }

  @Test
  void shouldReturnDefaultValueWhenInputIsBlank() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result = (String) method.invoke(cookieHelper, "   ", "default-value");

    // Then
    assertThat(result).isEqualTo("default-value");
  }

  @Test
  void shouldReturnDefaultValueWhenInputIsEmpty() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result = (String) method.invoke(cookieHelper, "", "default-value");

    // Then
    assertThat(result).isEqualTo("default-value");
  }

  @Test
  void shouldThrowExceptionWhenBothInputAndDefaultAreNull() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When/Then
    assertThatThrownBy(() -> method.invoke(cookieHelper, null, null))
        .hasCauseInstanceOf(IllegalArgumentException.class)
        .hasStackTraceContaining("Input string cannot be null or blank");
  }

  @Test
  void shouldThrowExceptionWhenBothInputAndDefaultAreBlank() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When/Then
    assertThatThrownBy(() -> method.invoke(cookieHelper, "   ", "   "))
        .hasCauseInstanceOf(IllegalArgumentException.class)
        .hasStackTraceContaining("Input string cannot be null or blank");
  }

  @Test
  void shouldThrowExceptionWhenInputIsNullAndDefaultIsBlank() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When/Then
    assertThatThrownBy(() -> method.invoke(cookieHelper, null, "  "))
        .hasCauseInstanceOf(IllegalArgumentException.class)
        .hasStackTraceContaining("Input string cannot be null or blank");
  }

  @Test
  void shouldThrowExceptionWhenInputIsBlankAndDefaultIsNull() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When/Then
    assertThatThrownBy(() -> method.invoke(cookieHelper, "  ", null))
        .hasCauseInstanceOf(IllegalArgumentException.class)
        .hasStackTraceContaining("Input string cannot be null or blank");
  }

  @Test
  void shouldTrimBothInputAndDefaultValue() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result1 = (String) method.invoke(cookieHelper, "  input  ", "default");
    String result2 = (String) method.invoke(cookieHelper, null, "  default  ");

    // Then
    assertThat(result1).isEqualTo("input");
    assertThat(result2).isEqualTo("default");
  }

  @Test
  void shouldHandleInputWithOnlySpaces() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result = (String) method.invoke(cookieHelper, "     ", "fallback");

    // Then
    assertThat(result).isEqualTo("fallback");
  }

  @Test
  void shouldHandleInputWithTabsAndNewlines() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result1 = (String) method.invoke(cookieHelper, "\t\n  \r", "fallback");
    String result2 = (String) method.invoke(cookieHelper, "\tvalid\n", "fallback");

    // Then
    assertThat(result1).isEqualTo("fallback");
    assertThat(result2).isEqualTo("valid");
  }

  @Test
  void shouldReturnInputWhenBothInputAndDefaultAreValid() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result = (String) method.invoke(cookieHelper, "input-value", "default-value");

    // Then
    assertThat(result).isEqualTo("input-value");
  }

  @Test
  void shouldHandleSpecialCharactersInInput() throws Exception {
    // Given
    var method = CookieHelper.class.getDeclaredMethod("safeString", String.class, String.class);
    method.setAccessible(true);

    // When
    String result = (String) method.invoke(cookieHelper, "  !@#$%^&*()  ", "default");

    // Then
    assertThat(result).isEqualTo("!@#$%^&*()");
  }

  @Test
  void shouldReturnCookieWhenAccessTokenExists() {
    // Given
    Cookie accessTokenCookie = new Cookie("ACCESS_TOKEN", "token-value");
    Cookie[] cookies = {accessTokenCookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo("ACCESS_TOKEN");
    assertThat(result.get().getValue()).isEqualTo("token-value");
  }

  @Test
  void shouldReturnCookieWhenRefreshTokenExists() {
    // Given
    Cookie refreshTokenCookie = new Cookie("REFRESH_TOKEN", "refresh-value");
    Cookie[] cookies = {refreshTokenCookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.REFRESH_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo("REFRESH_TOKEN");
    assertThat(result.get().getValue()).isEqualTo("refresh-value");
  }

  @Test
  void shouldReturnEmptyWhenCookieDoesNotExist() {
    // Given
    Cookie otherCookie = new Cookie("OTHER_COOKIE", "value");
    Cookie[] cookies = {otherCookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isEmpty();
  }

  @Test
  void shouldReturnEmptyWhenNoCookiesPresent() {
    // Given
    when(request.getCookies()).thenReturn(null);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isEmpty();
  }

  @Test
  void shouldReturnEmptyWhenCookiesArrayIsEmpty() {
    // Given
    Cookie[] cookies = {};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isEmpty();
  }

  @Test
  void shouldReturnCorrectCookieFromMultipleCookies() {
    // Given
    Cookie cookie1 = new Cookie("SOME_COOKIE", "value1");
    Cookie cookie2 = new Cookie("ACCESS_TOKEN", "target-value");
    Cookie cookie3 = new Cookie("ANOTHER_COOKIE", "value3");
    Cookie[] cookies = {cookie1, cookie2, cookie3};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo("ACCESS_TOKEN");
    assertThat(result.get().getValue()).isEqualTo("target-value");
  }

  @Test
  void shouldReturnFirstMatchingCookieWhenMultipleMatchesExist() {
    // Given
    Cookie cookie1 = new Cookie("ACCESS_TOKEN", "first-value");
    Cookie cookie2 = new Cookie("ACCESS_TOKEN", "second-value");
    Cookie[] cookies = {cookie1, cookie2};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getValue()).isEqualTo("first-value");
  }

  @ParameterizedTest
  @EnumSource(CookieType.class)
  void shouldHandleAllCookieTypes(CookieType type) {
    // Given
    Cookie cookie = new Cookie(type.name(), "test-value");
    Cookie[] cookies = {cookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, type);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo(type.name());
  }

  @Test
  void shouldReturnEmptyWhenCookieNameDoesNotMatchExactly() {
    // Given
    Cookie cookie = new Cookie("access_token", "value"); // lowercase
    Cookie[] cookies = {cookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isEmpty();
  }

  @Test
  void shouldHandleCookiesWithEmptyValues() {
    // Given
    Cookie cookie = new Cookie("ACCESS_TOKEN", "");
    Cookie[] cookies = {cookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getValue()).isEmpty();
  }

  @Test
  void shouldHandleCookiesWithNullValues() {
    // Given
    Cookie cookie = new Cookie("ACCESS_TOKEN", null);
    Cookie[] cookies = {cookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getValue()).isNull();
  }

  @Test
  void shouldNotModifyOriginalCookies() {
    // Given
    Cookie originalCookie = new Cookie("ACCESS_TOKEN", "original-value");
    Cookie[] cookies = {originalCookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(originalCookie.getValue()).isEqualTo("original-value");
    assertThat(originalCookie.getName()).isEqualTo("ACCESS_TOKEN");
  }

  @Test
  void shouldHandleLargeCookieArray() {
    // Given
    Cookie[] cookies = new Cookie[100];
    for (int i = 0; i < 99; i++) {
      cookies[i] = new Cookie("COOKIE_" + i, "value" + i);
    }
    cookies[99] = new Cookie("ACCESS_TOKEN", "target-value");
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> result = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getValue()).isEqualTo("target-value");
  }

  @Test
  void shouldReturnEmptyForBothTokenTypesWhenNoCookies() {
    // Given
    when(request.getCookies()).thenReturn(null);

    // When
    Optional<Cookie> accessToken = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);
    Optional<Cookie> refreshToken = cookieHelper.getCookie(request, CookieType.REFRESH_TOKEN);

    // Then
    assertThat(accessToken).isEmpty();
    assertThat(refreshToken).isEmpty();
  }

  @Test
  void shouldDifferentiateBetweenAccessAndRefreshTokens() {
    // Given
    Cookie accessCookie = new Cookie("ACCESS_TOKEN", "access-value");
    Cookie refreshCookie = new Cookie("REFRESH_TOKEN", "refresh-value");
    Cookie[] cookies = {accessCookie, refreshCookie};
    when(request.getCookies()).thenReturn(cookies);

    // When
    Optional<Cookie> accessResult = cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN);
    Optional<Cookie> refreshResult = cookieHelper.getCookie(request, CookieType.REFRESH_TOKEN);

    // Then
    assertThat(accessResult).isPresent();
    assertThat(accessResult.get().getValue()).isEqualTo("access-value");
    assertThat(refreshResult).isPresent();
    assertThat(refreshResult.get().getValue()).isEqualTo("refresh-value");
  }
}
