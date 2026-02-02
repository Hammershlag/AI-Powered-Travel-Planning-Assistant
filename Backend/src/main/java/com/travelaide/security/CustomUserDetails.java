package com.travelaide.security;

import java.util.Collection;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

@Getter
public class CustomUserDetails extends User {
  private final String id;
  private final String name;
  private final String language;

  public CustomUserDetails(
      String id,
      String username,
      String password,
      Collection<? extends GrantedAuthority> authorities,
      String name,
      String language) {
    super(username, password, authorities);
    this.id = id;
    this.name = name;
    this.language = language;
  }
}
