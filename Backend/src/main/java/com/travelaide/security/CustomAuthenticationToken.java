package com.travelaide.security;

import lombok.Getter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

@Getter
public class CustomAuthenticationToken extends UsernamePasswordAuthenticationToken {
  private final CustomUserDetails customUserDetails;

  public CustomAuthenticationToken(CustomUserDetails customUserDetails) {
    super(
        customUserDetails.getUsername(),
        customUserDetails.getPassword(),
        customUserDetails.getAuthorities());
    this.customUserDetails = customUserDetails;
  }
}
