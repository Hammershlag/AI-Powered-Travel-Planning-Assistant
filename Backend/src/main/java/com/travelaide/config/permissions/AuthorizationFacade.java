package com.travelaide.config.permissions;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationFacade {

  private final CustomPermissionEvaluator permissionEvaluator;

  public AuthorizationFacade(CustomPermissionEvaluator permissionEvaluator) {
    this.permissionEvaluator = permissionEvaluator;
  }

  public AuthorizationManager<RequestAuthorizationContext> hasAnyRole(String... roles) {
    return (authentication, context) ->
        new AuthorizationDecision(permissionEvaluator.hasAnyRole(roles));
  }

  public AuthorizationManager<RequestAuthorizationContext> hasRole(String role) {
    return (authentication, context) ->
        new AuthorizationDecision(permissionEvaluator.hasRole(role));
  }

  public AuthorizationManager<RequestAuthorizationContext> custom(
      java.util.function.Supplier<Boolean> condition) {
    return (authentication, context) -> new AuthorizationDecision(condition.get());
  }
}
