package com.travelaide.cookie;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class CookieHelper {

  private final CookieConfig cookieConfig;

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
      return Optional.empty();
    }
    return Arrays.stream(request.getCookies())
        .filter(c -> type.name().equals(c.getName()))
        .findFirst();
  }
}
