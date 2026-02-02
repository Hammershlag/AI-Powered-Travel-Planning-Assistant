package com.travelaide.config.permissions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("permissionEvaluator")
@Slf4j
public class CustomPermissionEvaluator {

  private boolean hasAnyRole(Authentication authentication, String[] roles) {
    log.trace("Checking roles: {}", (Object) roles);
    if (authentication == null || !authentication.isAuthenticated()) {
      return false;
    }

    return authentication.getAuthorities().stream()
        .anyMatch(
            grantedAuthority ->
                grantedAuthority != null
                    && java.util.Arrays.stream(roles)
                        .anyMatch(role -> grantedAuthority.getAuthority().equals("ROLE_" + role)));
  }

  public boolean hasAnyRole(String... roles) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return hasAnyRole(authentication, roles);
  }

  public boolean hasRole(String role) {
    return hasAnyRole(role);
  }
}
