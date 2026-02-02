package com.travelaide.cookie;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@RequiredArgsConstructor
@Component
@Slf4j
public class CookieHelper {

  private final CookieConfig cookieConfig;

  public Cookie createCookie(CookieType type, String value) {
    Cookie cookie = new Cookie(type.getCookieName(), safeString(value, null));
    cookie.setHttpOnly(true);
    cookie.setPath(safeString(cookieConfig.getPath(), "/"));
    cookie.setMaxAge(maxAge(type));
    cookie.setSecure(cookieConfig.isSecure());
    cookie.setDomain(safeString(cookieConfig.getDomain(), null));

    try {
      log.debug(
          "Creating cookie: type={}, name={}, path={}, domain={}, maxAge={}, secure={}, httpOnly={}",
          type,
          cookie.getName(),
          cookie.getPath(),
          cookie.getDomain(),
          cookie.getMaxAge(),
          cookie.getSecure(),
          cookie.isHttpOnly());
    } catch (Exception ignored) {
    }

    return cookie;
  }

  public Cookie deleteCookie(CookieType type) {
    Cookie cookie = new Cookie(type.getCookieName(), null);
    cookie.setHttpOnly(true);
    cookie.setPath(safeString(cookieConfig.getPath(), "/"));
    cookie.setMaxAge(0);
    cookie.setSecure(cookieConfig.isSecure());
    cookie.setDomain(safeString(cookieConfig.getDomain(), null));

    try {
      log.debug(
          "Deleting cookie: name={}, path={}, domain={}, secure={}",
          cookie.getName(),
          cookie.getPath(),
          cookie.getDomain(),
          cookie.getSecure());
    } catch (Exception ignored) {
    }

    return cookie;
  }

  private int maxAge(CookieType type) {
    return switch (type) {
      case ACCESS_TOKEN -> cookieConfig.getMaxAge().getAccessToken();
      case REFRESH_TOKEN -> cookieConfig.getMaxAge().getRefreshToken();
    };
  }

  private String safeString(String input, String defaultValue) {
    if (input != null && !input.isBlank()) {
      return input.trim();
    }
    if (defaultValue != null && !defaultValue.isBlank()) {
      return defaultValue.trim();
    }
    throw new IllegalArgumentException("Input string cannot be null or blank");
  }

  public Optional<Cookie> getCookie(HttpServletRequest request, CookieType type) {
    if (request.getCookies() == null) {
      log.debug("No cookies present on request when looking for {}", type);
      return Optional.empty();
    }
    return Arrays.stream(request.getCookies())
        .filter(c -> type.name().equals(c.getName()))
        .findFirst()
        .map(
            c -> {
              try {
                log.debug(
                    "Found cookie on request: name={}, domain={}, path={}, maxAge={}",
                    c.getName(),
                    c.getDomain(),
                    c.getPath(),
                    c.getMaxAge());
              } catch (Exception ignored) {
              }
              return c;
            });
  }
}
