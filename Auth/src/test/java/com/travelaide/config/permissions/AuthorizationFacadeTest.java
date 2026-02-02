package com.travelaide.config.permissions;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authorization.AuthorizationDecision;

public class AuthorizationFacadeTest {

  private CustomPermissionEvaluator customPermissionEvaluator;
  private ServicePermissionEvaluator servicePermissionEvaluator;
  private AuthorizationFacade facade;

  @BeforeEach
  void setUp() {
    customPermissionEvaluator = mock(CustomPermissionEvaluator.class);
    servicePermissionEvaluator = mock(ServicePermissionEvaluator.class);

    facade = new AuthorizationFacade(customPermissionEvaluator, servicePermissionEvaluator);
  }

  @Test
  void testHasRole() {
    when(customPermissionEvaluator.hasRole("ADMIN")).thenReturn(true);

    AuthorizationDecision decision = facade.hasRole("ADMIN").check(null, null);

    assertTrue(decision.isGranted());
    verify(customPermissionEvaluator).hasRole("ADMIN");
  }

  @Test
  void testHasAnyRole() {
    when(customPermissionEvaluator.hasAnyRole("ADMIN", "USER")).thenReturn(true);

    AuthorizationDecision decision = facade.hasAnyRole("ADMIN", "USER").check(null, null);

    assertTrue(decision.isGranted());
    verify(customPermissionEvaluator).hasAnyRole("ADMIN", "USER");
  }

  @Test
  void testCustomConditionTrue() {
    Supplier<Boolean> condition = () -> true;

    AuthorizationDecision decision = facade.custom(condition).check(null, null);

    assertTrue(decision.isGranted());
  }

  @Test
  void testCustomConditionFalse() {
    Supplier<Boolean> condition = () -> false;

    AuthorizationDecision decision = facade.custom(condition).check(null, null);

    assertFalse(decision.isGranted());
  }

  @Test
  void testIsService() {
    when(servicePermissionEvaluator.isService()).thenReturn(true);

    AuthorizationDecision decision = facade.isService().check(null, null);

    assertTrue(decision.isGranted());
    verify(servicePermissionEvaluator).isService();
  }
}
