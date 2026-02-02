package com.travelaide.auth;

import com.travelaide.auditlog.AuditLogFacade;
import com.travelaide.config.jwt.JwtTokenProvider;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import com.travelaide.exceptions.exceptions.JwtTokenException;
import com.travelaide.user.Status;
import com.travelaide.user.User;
import com.travelaide.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
  private final AuthenticationManager authenticationManager;
  private final JwtTokenProvider jwtTokenProvider;
  private final UserService userService;
  private final AuditLogFacade auditLogFacade;
  private final Clock clock;

  @Override
  public String refreshToken(String refreshToken, HttpServletRequest request)
      throws JwtTokenException, AuthenticationException {
    try {
      if (jwtTokenProvider.validateToken(refreshToken)) {
        String email = jwtTokenProvider.getEmail(refreshToken);

        User user = userService.getUser(email);

        var token = jwtTokenProvider.generateAccessToken(email, user.getRoles());
        auditLogFacade.logSuccessfulTokenRefresh(email, request);
        return token;
      }
    } catch (Exception e) {
      String email = jwtTokenProvider.getEmail(refreshToken);
      email = email != null ? email : "unknown";
      auditLogFacade.logFailedTokenRefresh(email, request, e.getMessage());
      throw e;
    }

    return null;
  }

  @SneakyThrows
  @Override
  public JwtAuthResponse login(LoginDto loginDto, HttpServletRequest request) {
    Authentication authentication;
    User user;

    log.info("Attempting to authenticate user with email: {} - login", loginDto.getEmail());

    try {
      authentication =
          authenticationManager.authenticate(
              new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword()));

      SecurityContextHolder.getContext().setAuthentication(authentication);

      user = userService.getUser(loginDto.getEmail());

      validateUserStatus(user);

      userService.updateLastLogin(user);

      String accessToken =
          jwtTokenProvider.generateAccessToken(authentication.getName(), user.getRoles());
      String refreshToken = jwtTokenProvider.generateRefreshToken(authentication.getName());

      auditLogFacade.logSuccessfulLogin(loginDto.getEmail(), request);

      log.info(
          "Generated tokens for user {}: accessTokenPresent={}, refreshTokenPresent={}",
          loginDto.getEmail(),
          accessToken != null,
          refreshToken != null);
      log.debug(
          "Access token preview: {}",
          accessToken != null && accessToken.length() > 10
              ? accessToken.substring(0, 10) + "..."
              : accessToken);
      log.debug(
          "Refresh token preview: {}",
          refreshToken != null && refreshToken.length() > 10
              ? refreshToken.substring(0, 10) + "..."
              : refreshToken);

      return new JwtAuthResponse(accessToken, refreshToken);

    } catch (Exception e) {
      auditLogFacade.logFailedLogin(loginDto.getEmail(), request, e.getMessage());

      log.error("Authentication error for user {}: {}", loginDto.getEmail(), e.getMessage(), e);

      throw new AuthenticationException("Authentication failed: " + e.getMessage());
    }
  }

  private void validateUserStatus(User user) throws AuthenticationException {
    if (user.getStatus() != Status.ACTIVE) {
      throw new AuthenticationException("User is not active");
    }

    if (user.getDisabledAt() != null && user.getDisabledAt().isBefore(LocalDateTime.now(clock))) {
      throw new AuthenticationException("User is disabled");
    }
  }
}
