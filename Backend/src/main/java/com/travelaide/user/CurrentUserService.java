package com.travelaide.user;

import com.travelaide.security.CustomAuthenticationToken;
import com.travelaide.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;


@Service
public class CurrentUserService {

  public UserData getCurrentUser() {
    CustomUserDetails userDetails = getUserDetails();
    return UserData.builder()
        .email(userDetails.getUsername())
        .firstName(userDetails.getName())
        .language(Locale.of(userDetails.getLanguage()))
        .build();
  }

  public String getName() {
    CustomUserDetails userDetails = getUserDetails();
    return userDetails.getName();
  }

  public Locale getLanguage() {
    CustomUserDetails userDetails = getUserDetails();
    return Locale.of(userDetails.getLanguage());
  }

  public String getEmail() {
    CustomAuthenticationToken authentication = getAuthentication();
    Object principal = authentication.getPrincipal();
    if (principal == null) {
      throw new IllegalStateException("Authenticated principal is null");
    }
    return (String) principal;
  }

  public String getId() {
    CustomUserDetails userDetails = getUserDetails();
    return userDetails.getId();
  }

  public User getUser() {
    return new User(getId(), getEmail());
  }

  private CustomAuthenticationToken getAuthentication() {
    SecurityContext context = SecurityContextHolder.getContext();
    if (context == null) {
      throw new IllegalStateException(
          "No SecurityContext available - are you calling CurrentUserService from a thread without SecurityContext?");
    }
    Authentication auth = context.getAuthentication();
    if (auth == null) {
      throw new IllegalStateException(
          "No Authentication available in SecurityContext - user is not authenticated or the SecurityContext was not propagated to this thread.");
    }
    if (!(auth instanceof CustomAuthenticationToken)) {
      throw new IllegalStateException(
          "Authentication is not of type CustomAuthenticationToken: " + auth.getClass().getName());
    }
    return (CustomAuthenticationToken) auth;
  }

  private CustomUserDetails getUserDetails() {
    CustomAuthenticationToken authentication = getAuthentication();
    CustomUserDetails details = authentication.getCustomUserDetails();
    if (details == null) {
      throw new IllegalStateException("CustomUserDetails is null in CustomAuthenticationToken");
    }
    return details;
  }
}
