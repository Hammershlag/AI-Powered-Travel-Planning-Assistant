package com.travelaide.auth.apikey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

class ServiceAuthenticationFilterTest {

  private ServiceAuthenticationFilter filter;
  private ServiceKeyAuthenticationService authService;
  private RateLimitingService rateLimitingService;

  @BeforeEach
  void setUp() {
    filter = new ServiceAuthenticationFilter();
    authService = mock(ServiceKeyAuthenticationService.class);
    rateLimitingService = mock(RateLimitingService.class);

    try {
      var f1 = ServiceAuthenticationFilter.class.getDeclaredField("authService");
      f1.setAccessible(true);
      f1.set(filter, authService);

      var f2 = ServiceAuthenticationFilter.class.getDeclaredField("rateLimitingService");
      f2.setAccessible(true);
      f2.set(filter, rateLimitingService);

      var header = ServiceAuthenticationFilter.class.getDeclaredField("authKeyHeader");
      header.setAccessible(true);
      header.set(filter, "X-Auth-Key");
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    SecurityContextHolder.clearContext();
  }

  @Test
  void shouldNotFilter_nonAuthPaths() throws Exception {
    MockHttpServletRequest req = new MockHttpServletRequest("GET", "/other/path");
    assertThat(filter.shouldNotFilter(req)).isTrue();

    MockHttpServletRequest req2 = new MockHttpServletRequest("GET", "/auth/public-key/something");
    assertThat(filter.shouldNotFilter(req2)).isFalse();
  }

  @Test
  void doFilterInternal_noHeader_callsChain() throws Exception {
    MockHttpServletRequest req = new MockHttpServletRequest("GET", "/auth/public-key");
    MockHttpServletResponse resp = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    filter.doFilterInternal(req, resp, chain);

    verify(chain).doFilter(req, resp);
  }

  @Test
  void doFilterInternal_invalidKey_returns401() throws Exception {
    MockHttpServletRequest req = new MockHttpServletRequest("GET", "/auth/public-key");
    req.addHeader("X-Auth-Key", "bad");
    req.setRemoteAddr("1.2.3.4");
    MockHttpServletResponse resp = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    when(authService.validateAuthenticationKey("bad", "1.2.3.4")).thenReturn(false);

    filter.doFilterInternal(req, resp, chain);

    assertThat(resp.getStatus()).isEqualTo(401);
    assertThat(resp.getContentAsString()).contains("Invalid authentication key");
    verify(chain, never()).doFilter(req, resp);
  }

  @Test
  void doFilterInternal_rateLimitExceeded_returns429() throws Exception {
    MockHttpServletRequest req = new MockHttpServletRequest("GET", "/auth/public-key");
    req.addHeader("X-Auth-Key", "good");
    req.setRemoteAddr("1.2.3.4");
    MockHttpServletResponse resp = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    ServiceAuthenticationKey key = ServiceAuthenticationKey.builder().serviceName("s").build();
    when(authService.validateAuthenticationKey("good", "1.2.3.4")).thenReturn(true);
    when(authService.getServiceByAuthKey("good")).thenReturn(key);
    when(rateLimitingService.isAllowed(key, "1.2.3.4")).thenReturn(false);

    filter.doFilterInternal(req, resp, chain);

    assertThat(resp.getStatus()).isEqualTo(429);
    assertThat(resp.getContentAsString()).contains("Rate limit exceeded");
    verify(chain, never()).doFilter(req, resp);
  }

  @Test
  void doFilterInternal_validatesAndSetsSecurityContext_and_callsChain() throws Exception {
    MockHttpServletRequest req = new MockHttpServletRequest("GET", "/auth/public-key");
    req.addHeader("X-Auth-Key", "good");
    req.setRemoteAddr("1.2.3.4");
    MockHttpServletResponse resp = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    ServiceAuthenticationKey key = ServiceAuthenticationKey.builder().serviceName("s").build();
    when(authService.validateAuthenticationKey("good", "1.2.3.4")).thenReturn(true);
    when(authService.getServiceByAuthKey("good")).thenReturn(key);
    when(rateLimitingService.isAllowed(key, "1.2.3.4")).thenReturn(true);

    filter.doFilterInternal(req, resp, chain);

    verify(chain).doFilter(req, resp);
    var auth = SecurityContextHolder.getContext().getAuthentication();
    assertThat(auth).isNotNull();
    assertThat(auth.getPrincipal()).isEqualTo("s");
  }
}
