package com.travelaide.config.permissions;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.travelaide.auth.apikey.RateLimitingService;
import com.travelaide.auth.apikey.ServiceAuthenticationKey;
import com.travelaide.auth.apikey.ServiceAuthenticationToken;
import com.travelaide.auth.apikey.ServiceKeyAuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class ServicePermissionEvaluatorTest {
  private ServicePermissionEvaluator evaluator;
  private ServiceKeyAuthenticationService serviceKeyService;
  private RateLimitingService rateLimitingService;
  private HttpServletRequest request;
  private ServletRequestAttributes attributes;

  @BeforeEach
  void setUp() throws Exception {
    serviceKeyService = mock(ServiceKeyAuthenticationService.class);
    rateLimitingService = mock(RateLimitingService.class);

    evaluator = new ServicePermissionEvaluator();

    Field authKeyHeaderField = ServicePermissionEvaluator.class.getDeclaredField("authKeyHeader");
    authKeyHeaderField.setAccessible(true);
    authKeyHeaderField.set(evaluator, "X-Auth-Key");

    Field serviceKeyServiceField =
        ServicePermissionEvaluator.class.getDeclaredField("serviceKeyAuthenticationService");
    serviceKeyServiceField.setAccessible(true);
    serviceKeyServiceField.set(evaluator, serviceKeyService);

    Field rateLimitingField =
        ServicePermissionEvaluator.class.getDeclaredField("rateLimitingService");
    rateLimitingField.setAccessible(true);
    rateLimitingField.set(evaluator, rateLimitingService);

    request = mock(HttpServletRequest.class);
    attributes = new ServletRequestAttributes(request);
    RequestContextHolder.setRequestAttributes(attributes);

    SecurityContext context = SecurityContextHolder.createEmptyContext();
    SecurityContextHolder.setContext(context);
  }

  @Test
  void testIsServiceAlreadyAuthenticated() {
    ServiceAuthenticationToken token =
        new ServiceAuthenticationToken("test-service", Collections.emptyList());
    token.setAuthenticated(true);

    SecurityContextHolder.getContext().setAuthentication(token);

    assertTrue(evaluator.isService());
  }

  @Test
  void testMissingAuthHeader() {
    when(request.getHeader("X-Auth-Key")).thenReturn(null);

    assertFalse(evaluator.isService());
  }

  @Test
  void testInvalidAuthKey() {
    when(request.getHeader("X-Auth-Key")).thenReturn("bad-key");
    when(request.getRemoteAddr()).thenReturn("127.0.0.1");
    when(serviceKeyService.validateAuthenticationKey("bad-key", "127.0.0.1")).thenReturn(false);

    assertFalse(evaluator.isService());
  }

  @Test
  void testServiceKeyNotFound() {
    when(request.getHeader("X-Auth-Key")).thenReturn("good-key");
    when(request.getRemoteAddr()).thenReturn("127.0.0.1");
    when(serviceKeyService.validateAuthenticationKey("good-key", "127.0.0.1")).thenReturn(true);
    when(serviceKeyService.getServiceByAuthKey("good-key")).thenReturn(null);

    assertFalse(evaluator.isService());
  }

  @Test
  void testRateLimitExceeded() {
    when(request.getHeader("X-Auth-Key")).thenReturn("good-key");
    when(request.getRemoteAddr()).thenReturn("127.0.0.1");
    when(serviceKeyService.validateAuthenticationKey("good-key", "127.0.0.1")).thenReturn(true);

    ServiceAuthenticationKey serviceKey = mock(ServiceAuthenticationKey.class);
    when(serviceKey.getServiceName()).thenReturn("service-A");
    when(serviceKeyService.getServiceByAuthKey("good-key")).thenReturn(serviceKey);

    when(rateLimitingService.isAllowed(serviceKey, "127.0.0.1")).thenReturn(false);

    assertFalse(evaluator.isService());
  }

  @Test
  void testSuccessfulAuthentication() {
    when(request.getHeader("X-Auth-Key")).thenReturn("good-key");
    when(request.getRemoteAddr()).thenReturn("127.0.0.1");
    when(serviceKeyService.validateAuthenticationKey("good-key", "127.0.0.1")).thenReturn(true);

    ServiceAuthenticationKey serviceKey = mock(ServiceAuthenticationKey.class);
    when(serviceKey.getServiceName()).thenReturn("service-A");
    when(serviceKeyService.getServiceByAuthKey("good-key")).thenReturn(serviceKey);
    when(rateLimitingService.isAllowed(serviceKey, "127.0.0.1")).thenReturn(true);

    assertTrue(evaluator.isService());
    assertTrue(
        SecurityContextHolder.getContext().getAuthentication()
            instanceof ServiceAuthenticationToken);
    assertEquals(
        "service-A", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
  }
}
