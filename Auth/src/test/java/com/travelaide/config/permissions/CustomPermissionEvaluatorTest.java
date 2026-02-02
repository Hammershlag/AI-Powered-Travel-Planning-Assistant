package com.travelaide.config.permissions;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class CustomPermissionEvaluatorTest {

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void hasRole_whenAuthenticationHasRole_returnsTrue() {
    var authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    var auth = new UsernamePasswordAuthenticationToken("user", "pass", authorities);
    SecurityContextHolder.getContext().setAuthentication(auth);

    CustomPermissionEvaluator evaluator = new CustomPermissionEvaluator();

    assertTrue(evaluator.hasRole("ADMIN"));
    assertTrue(evaluator.hasAnyRole("ADMIN", "USER"));
  }

  @Test
  void hasAnyRole_whenUnauthenticated_returnsFalse() {
    var unauth = new UsernamePasswordAuthenticationToken("user", "pass");
    SecurityContextHolder.getContext().setAuthentication(unauth);

    CustomPermissionEvaluator evaluator = new CustomPermissionEvaluator();

    assertFalse(evaluator.hasAnyRole("ADMIN"));
  }

  @Test
  void hasAnyRole_whenNoAuthentication_returnsFalse() {
    SecurityContextHolder.clearContext();

    CustomPermissionEvaluator evaluator = new CustomPermissionEvaluator();

    assertFalse(evaluator.hasAnyRole("ADMIN"));
  }
}
