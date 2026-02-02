package com.travelaide.config.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.travelaide.cookie.CookieHelper;
import com.travelaide.cookie.CookieType;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

  @Mock private JwtTokenProvider jwtTokenProvider;
  @Mock private CookieHelper cookieHelper;
  @Mock private FilterChain filterChain;

  private JwtAuthenticationFilter filter;

  @BeforeEach
  void setUp() {
    filter = new JwtAuthenticationFilter(jwtTokenProvider, cookieHelper);
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void shouldSkipPublicPathsAndCallChain() throws Exception {
    String[] paths =
        new String[] {
          "/api/auth/login",
          "/api/auth/register",
          "/api/auth/refresh/token",
          "/api/auth/public-key",
          "/api/auth/jwks",
          "/api/auth/validate/new-user/abc"
        };

    for (String path : paths) {
      MockHttpServletRequest req = new MockHttpServletRequest();
      MockHttpServletResponse res = new MockHttpServletResponse();
      req.setRequestURI(path);

      filter.doFilterInternal(req, res, filterChain);

      verify(filterChain, times(1)).doFilter(req, res);
      reset(filterChain);
    }
  }

  @Test
  void shouldThrowWhenNoAccessToken() throws Exception {
    MockHttpServletRequest req = new MockHttpServletRequest();
    MockHttpServletResponse res = new MockHttpServletResponse();
    req.setRequestURI("/api/secure/resource");

    when(cookieHelper.getCookie(req, CookieType.ACCESS_TOKEN)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> filter.doFilterInternal(req, res, filterChain))
        .isInstanceOf(AuthenticationException.class);

    verify(filterChain, never()).doFilter(req, res);
  }

  @Test
  void shouldSetAuthenticationWhenTokenValid() throws Exception {
    MockHttpServletRequest req = new MockHttpServletRequest();
    MockHttpServletResponse res = new MockHttpServletResponse();
    req.setRequestURI("/api/secure/resource");

    Cookie c = new Cookie(CookieType.ACCESS_TOKEN.name(), "tkn-1");
    when(cookieHelper.getCookie(req, CookieType.ACCESS_TOKEN)).thenReturn(Optional.of(c));

    when(jwtTokenProvider.validateToken("tkn-1")).thenReturn(true);
    when(jwtTokenProvider.getEmail("tkn-1")).thenReturn("u@e.com");
    when(jwtTokenProvider.getRoles("tkn-1")).thenReturn(List.of("USER"));

    filter.doFilterInternal(req, res, filterChain);

    verify(filterChain, times(1)).doFilter(req, res);

    var auth = SecurityContextHolder.getContext().getAuthentication();
    assertThat(auth).isNotNull();
    assertThat(auth.getName()).isEqualTo("u@e.com");
    assertThat(auth.getAuthorities()).isNotEmpty();
  }
}
