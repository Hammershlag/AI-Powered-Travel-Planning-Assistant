package com.travelaide.cookie;

import lombok.Getter;


@Getter
public enum CookieType {
  ACCESS_TOKEN("ACCESS_TOKEN"),
  REFRESH_TOKEN("REFRESH_TOKEN");

  private final String cookieName;

  CookieType(String cookieName) {
    this.cookieName = cookieName;
  }
}
