package com.travelaide.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.travelaide.auditlog.AuditLogFacade;
import com.travelaide.config.jwt.JwtTokenProvider;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import com.travelaide.exceptions.exceptions.JwtTokenException;
import com.travelaide.user.Status;
import com.travelaide.user.User;
import com.travelaide.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

  @Mock private AuthenticationManager authenticationManager;
  @Mock private JwtTokenProvider jwtTokenProvider;
  @Mock private UserService userService;
  @Mock private AuditLogFacade auditLogFacade;
  @Mock private Clock clock;

  @InjectMocks private AuthServiceImpl authService;

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
    reset(authenticationManager, jwtTokenProvider, userService, auditLogFacade, clock);
  }

  @Test
  void login_success_shouldReturnTokensAndUpdateLastLoginAndLog() throws AuthenticationException {
    LoginDto loginDto = new LoginDto("user@example.com", "password");
    HttpServletRequest request = mock(HttpServletRequest.class);

    Authentication auth =
        new UsernamePasswordAuthenticationToken(loginDto.getEmail(), null, Collections.emptyList());
    when(authenticationManager.authenticate(any())).thenReturn(auth);

    User user =
        User.builder()
            .email(loginDto.getEmail())
            .status(Status.ACTIVE)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .firstName("John")
            .birthDate(LocalDate.now())
            .language(java.util.Locale.ENGLISH)
            .roles(Set.of())
            .build();

    when(userService.getUser(loginDto.getEmail())).thenReturn(user);

    when(jwtTokenProvider.generateAccessToken(eq(loginDto.getEmail()), any()))
        .thenReturn("access-token-xyz");
    when(jwtTokenProvider.generateRefreshToken(eq(loginDto.getEmail())))
        .thenReturn("refresh-token-abc");

    JwtAuthResponse resp = authService.login(loginDto, request);

    assertThat(resp).isNotNull();
    assertThat(resp.getAccessToken()).isEqualTo("access-token-xyz");
    assertThat(resp.getRefreshToken()).isEqualTo("refresh-token-abc");

    verify(userService, times(1)).updateLastLogin(user);
    verify(auditLogFacade, times(1)).logSuccessfulLogin(eq(loginDto.getEmail()), eq(request));
  }

  @Test
  void login_shouldThrowWhenUserNotActive() throws AuthenticationException {
    LoginDto loginDto = new LoginDto("user2@example.com", "password");
    HttpServletRequest request = mock(HttpServletRequest.class);

    Authentication auth =
        new UsernamePasswordAuthenticationToken(loginDto.getEmail(), null, Collections.emptyList());
    when(authenticationManager.authenticate(any())).thenReturn(auth);

    User user =
        User.builder().email(loginDto.getEmail()).status(Status.PENDING_VERIFICATION).build();
    when(userService.getUser(loginDto.getEmail())).thenReturn(user);

    assertThatThrownBy(() -> authService.login(loginDto, request))
        .isInstanceOf(AuthenticationException.class);

    verify(auditLogFacade, times(1))
        .logFailedLogin(eq(loginDto.getEmail()), eq(request), anyString());
  }

  @Test
  void login_shouldHandleAuthenticationManagerException() {
    LoginDto loginDto = new LoginDto("user3@example.com", "badpwd");
    HttpServletRequest request = mock(HttpServletRequest.class);

    when(authenticationManager.authenticate(any()))
        .thenThrow(new RuntimeException("Bad credentials"));

    assertThatThrownBy(() -> authService.login(loginDto, request))
        .isInstanceOf(AuthenticationException.class)
        .hasMessageContaining("Authentication failed");

    verify(auditLogFacade, times(1))
        .logFailedLogin(eq(loginDto.getEmail()), eq(request), anyString());
  }

  @Test
  void refreshToken_whenValid_shouldReturnNewAccessTokenAndLog()
      throws JwtTokenException, AuthenticationException {
    String refreshToken = "valid-refresh";
    HttpServletRequest request = mock(HttpServletRequest.class);

    when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(true);
    when(jwtTokenProvider.getEmail(refreshToken)).thenReturn("user@example.com");

    User user =
        User.builder().email("user@example.com").roles(Set.of()).status(Status.ACTIVE).build();
    when(userService.getUser("user@example.com")).thenReturn(user);

    when(jwtTokenProvider.generateAccessToken("user@example.com", user.getRoles()))
        .thenReturn("new-access-token");

    String res = authService.refreshToken(refreshToken, request);

    assertThat(res).isEqualTo("new-access-token");
    verify(auditLogFacade, times(1)).logSuccessfulTokenRefresh("user@example.com", request);
  }

  @Test
  void refreshToken_whenInvalid_shouldReturnNullAndNotLogSuccess()
      throws JwtTokenException, AuthenticationException {
    String refreshToken = "invalid-refresh";
    HttpServletRequest request = mock(HttpServletRequest.class);

    when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(false);

    String res = authService.refreshToken(refreshToken, request);

    assertThat(res).isNull();
    verify(auditLogFacade, never()).logSuccessfulTokenRefresh(anyString(), any());
  }

  @Test
  void refreshToken_whenValidateThrows_shouldLogFailedAndRethrow() throws JwtTokenException {
    String refreshToken = "throws-refresh";
    HttpServletRequest request = mock(HttpServletRequest.class);

    when(jwtTokenProvider.validateToken(refreshToken))
        .thenThrow(new RuntimeException("parse error"));
    when(jwtTokenProvider.getEmail(refreshToken)).thenReturn(null);

    assertThatThrownBy(() -> authService.refreshToken(refreshToken, request))
        .isInstanceOf(RuntimeException.class);

    verify(auditLogFacade, times(1)).logFailedTokenRefresh(eq("unknown"), eq(request), anyString());
  }
}
