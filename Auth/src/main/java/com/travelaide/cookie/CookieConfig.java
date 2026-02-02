package com.travelaide.cookie;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.cookie")
public class CookieConfig {
  private String domain;
  private String path;
  private boolean secure;
  private boolean httpOnly;
  private String sameSite;

  private MaxAge maxAge = new MaxAge();

  @Getter
  @Setter
  public static class MaxAge {
    private int accessToken;
    private int refreshToken;
  }
}
