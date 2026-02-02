package com.travelaide.cookie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CookieHelperTest {

  @Test
  void createCookie_shouldUseConfigValues() {
    CookieConfig config = new CookieConfig();
    config.setPath("/app");
    config.setDomain("example.com");
    config.setSecure(true);
    config.setHttpOnly(true);
    config.getMaxAge().setAccessToken(3600);
    config.getMaxAge().setRefreshToken(7200);

    CookieHelper helper = new CookieHelper(config);

    Cookie cookie = helper.createCookie(CookieType.ACCESS_TOKEN, "my-token-value");

    assertThat(cookie.getName()).isEqualTo(CookieType.ACCESS_TOKEN.getCookieName());
    assertThat(cookie.getPath()).isEqualTo("/app");
    assertThat(cookie.getDomain()).isEqualTo("example.com");
    assertThat(cookie.getMaxAge()).isEqualTo(3600);
    assertThat(cookie.getSecure()).isTrue();
    assertThat(cookie.isHttpOnly()).isTrue();
    assertThat(cookie.getValue()).isEqualTo("my-token-value");
  }

  @Test
  void deleteCookie_shouldSetMaxAgeZeroAndKeepConfig() {
    CookieConfig config = new CookieConfig();
    config.setPath("/app");
    config.setDomain("example.com");
    config.setSecure(false);
    config.setHttpOnly(true);
    config.getMaxAge().setAccessToken(3600);

    CookieHelper helper = new CookieHelper(config);

    Cookie cookie = helper.deleteCookie(CookieType.REFRESH_TOKEN);

    assertThat(cookie.getName()).isEqualTo(CookieType.REFRESH_TOKEN.getCookieName());
    assertThat(cookie.getPath()).isEqualTo("/app");
    assertThat(cookie.getDomain()).isEqualTo("example.com");
    assertThat(cookie.getMaxAge()).isEqualTo(0);
    assertThat(cookie.getSecure()).isFalse();
    assertThat(cookie.isHttpOnly()).isTrue();
    assertThat(cookie.getValue()).isNull();
  }

  @Test
  void getCookie_shouldReturnEmptyWhenNoCookiesPresent() {
    CookieConfig config = new CookieConfig();
    CookieHelper helper = new CookieHelper(config);

    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getCookies()).thenReturn(null);

    Optional<Cookie> res = helper.getCookie(request, CookieType.ACCESS_TOKEN);

    assertThat(res).isEmpty();
  }

  @Test
  void getCookie_shouldFindCookieByName() {
    CookieConfig config = new CookieConfig();
    CookieHelper helper = new CookieHelper(config);

    HttpServletRequest request = mock(HttpServletRequest.class);
    Cookie present = new Cookie(CookieType.ACCESS_TOKEN.name(), "abc123");
    when(request.getCookies()).thenReturn(new Cookie[] {present});

    Optional<Cookie> res = helper.getCookie(request, CookieType.ACCESS_TOKEN);

    assertThat(res).isPresent();
    assertThat(res.get().getValue()).isEqualTo("abc123");
  }

  @Test
  void createCookie_withNullValue_shouldThrow() {
    CookieConfig config = new CookieConfig();
    config.setPath(null);
    config.setDomain(null);
    config.setSecure(false);
    config.getMaxAge().setAccessToken(100);

    CookieHelper helper = new CookieHelper(config);

    assertThatThrownBy(() -> helper.createCookie(CookieType.ACCESS_TOKEN, null))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
