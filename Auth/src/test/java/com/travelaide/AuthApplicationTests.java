package com.travelaide;

import com.travelaide.activation.token.ActivationTokenService;
import com.travelaide.auth.AuthControllerRest;
import com.travelaide.auth.AuthServiceImpl;
import com.travelaide.auth.apikey.RateLimitingService;
import com.travelaide.auth.apikey.ServiceKeyAuthenticationService;
import com.travelaide.config.jwt.JwtAuthenticationFilter;
import com.travelaide.config.jwt.JwtTokenProvider;
import com.travelaide.cookie.CookieHelper;
import com.travelaide.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@WebMvcTest(AuthControllerRest.class)
@ActiveProfiles("test")
class AuthApplicationTests {

  @MockitoBean private AuthServiceImpl authService;

  @MockitoBean private JwtTokenProvider jwtTokenProvider;

  @MockitoBean private JwtAuthenticationFilter jwtAuthenticationFilter;

  @MockitoBean private UserService userService;

  @MockitoBean private ActivationTokenService activationTokenService;

  @MockitoBean private ServiceKeyAuthenticationService serviceKeyAuthenticationService;

  @MockitoBean private RateLimitingService rateLimiterService;

  @MockitoBean private CookieHelper cookieHelper;

  @Test
  void contextLoads() {}
}
