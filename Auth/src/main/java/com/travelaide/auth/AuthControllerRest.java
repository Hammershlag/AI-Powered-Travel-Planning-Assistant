package com.travelaide.auth;

import com.travelaide.config.jwt.JwtTokenProvider;
import com.travelaide.cookie.CookieHelper;
import com.travelaide.cookie.CookieType;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import com.travelaide.user.User;
import com.travelaide.user.UserDto;
import com.travelaide.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/auth")
@Tag(
    name = "Authentication",
    description =
        "Endpoints for user authentication. "
            + "Keep in mind that all endpoints other than /login and /register require a valid JWT token in the Authorization header with a Bearer prefix")
public class AuthControllerRest {

  private final AuthService authService;

  private final UserService userService;
  private final JwtTokenProvider jwtTokenProvider;

  private final CookieHelper cookieHelper;

  @Operation(
      summary = "Login user",
      description = "Login user with provided credentials",
      tags = {"Authentication"})
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User logged in successfully",
            content = @Content(schema = @Schema(implementation = JwtAuthResponse.class))),
        @ApiResponse(
            responseCode = "406",
            description = "Something went wrong, message will be provided",
            content = @Content),
      })
  @SneakyThrows
  @PostMapping("/login")
  public ResponseEntity<String> login(
      @RequestBody LoginDto loginDto, HttpServletRequest request, HttpServletResponse response) {
    log.info("Login attempt for user: {} from {}", loginDto.getEmail(), request.getRemoteAddr());
    log.debug(
        "Request headers for login: Origin={}, User-Agent={}",
        request.getHeader("Origin"),
        request.getHeader("User-Agent"));

    try {
      JwtAuthResponse jwtAuthResponse = authService.login(loginDto, request);

      if (jwtAuthResponse == null) {
        log.warn("AuthService returned null JwtAuthResponse for user {}", loginDto.getEmail());
        throw new AuthenticationException("Login failed - no tokens returned");
      }

      log.info("Authentication successful for user {}", loginDto.getEmail());
      log.debug(
          "Access token present: {} , Refresh token present: {}",
          jwtAuthResponse.getAccessToken() != null,
          jwtAuthResponse.getRefreshToken() != null);
      log.debug(
          "Access token length: {}, Refresh token length: {}",
          jwtAuthResponse.getAccessToken() != null ? jwtAuthResponse.getAccessToken().length() : 0,
          jwtAuthResponse.getRefreshToken() != null
              ? jwtAuthResponse.getRefreshToken().length()
              : 0);

      Cookie accessTokenCookie =
          cookieHelper.createCookie(CookieType.ACCESS_TOKEN, jwtAuthResponse.getAccessToken());
      Cookie refreshTokenCookie =
          cookieHelper.createCookie(CookieType.REFRESH_TOKEN, jwtAuthResponse.getRefreshToken());

      log.debug(
          "Prepared access cookie: name={}, path={}, domain={}, maxAge={}, secure={}, httpOnly={}",
          accessTokenCookie.getName(),
          accessTokenCookie.getPath(),
          accessTokenCookie.getDomain(),
          accessTokenCookie.getMaxAge(),
          accessTokenCookie.getSecure(),
          accessTokenCookie.isHttpOnly());
      log.debug(
          "Prepared refresh cookie: name={}, path={}, domain={}, maxAge={}, secure={}, httpOnly={}",
          refreshTokenCookie.getName(),
          refreshTokenCookie.getPath(),
          refreshTokenCookie.getDomain(),
          refreshTokenCookie.getMaxAge(),
          refreshTokenCookie.getSecure(),
          refreshTokenCookie.isHttpOnly());

      response.addCookie(accessTokenCookie);
      response.addCookie(refreshTokenCookie);

      log.info("Login response cookies set for user {}", loginDto.getEmail());

      return new ResponseEntity<>("Login successful", HttpStatus.OK);

    } catch (Exception e) {
      log.error(
          "Login failed for user {} from {}. Origin={}, User-Agent={}. Error: {}",
          loginDto.getEmail(),
          request.getRemoteAddr(),
          request.getHeader("Origin"),
          request.getHeader("User-Agent"),
          e.getMessage(),
          e);
      throw e;
    }
  }

  @Operation(
      summary = "Logout user",
      description = "Logout user with provided access token",
      tags = {"Authentication"})
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User logged out successfully",
            content = @Content),
        @ApiResponse(
            responseCode = "406",
            description = "Something went wrong, message will be provided",
            content = @Content),
      })
  @SneakyThrows
  @PostMapping("/logout")
  public ResponseEntity<String> logout(HttpServletResponse response) {
    Cookie accessTokenCookie = cookieHelper.deleteCookie(CookieType.ACCESS_TOKEN);
    Cookie refreshTokenCookie = cookieHelper.deleteCookie(CookieType.REFRESH_TOKEN);

    response.addCookie(accessTokenCookie);
    response.addCookie(refreshTokenCookie);

    return ResponseEntity.ok("Logout successful");
  }

  @Operation(
      summary = "Register user",
      description = "Register user with provided credentials",
      tags = {"Authentication"})
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User created successfully",
            content = @Content),
        @ApiResponse(
            responseCode = "406",
            description = "Something went wrong, message will be provided",
            content = @Content),
      })
  @SneakyThrows
  @PostMapping("/register")
  public ResponseEntity<String> createUser(
      @RequestBody UserDto userDto, HttpServletRequest request) {

    userService.createUser(userDto, request);

    return ResponseEntity.ok("User created successfully");
  }

  @Operation(
      summary = "Refresh token",
      description =
          "Refresh access token with provided refresh token. Only access token and token type are returned in the body of JWTAutResponse",
      tags = {"Authentication"})
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Token refreshed successfully",
            content = {
              @Content(
                  mediaType = "application/json",
                  schema = @Schema(implementation = JwtAuthResponse.class))
            }),
        @ApiResponse(
            responseCode = "406",
            description = "Invalid refresh token - no token provided",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "JWT token exception - token expired or no user found",
            content = @Content),
      })
  @SneakyThrows
  @PostMapping("/refresh/token")
  public ResponseEntity<String> refresh(HttpServletRequest request, HttpServletResponse response) {
    String refreshToken =
        cookieHelper
            .getCookie(request, CookieType.REFRESH_TOKEN)
            .map(Cookie::getValue)
            .orElse(null);
    String cleanedRefreshToken = refreshToken != null ? refreshToken.trim() : null;
    String accessToken = authService.refreshToken(cleanedRefreshToken, request);

    if (accessToken == null) {
      throw new AuthenticationException("Invalid refresh token");
    }

    Cookie accessTokenCookie = cookieHelper.createCookie(CookieType.ACCESS_TOKEN, accessToken);
    Cookie refreshTokenCookie =
        cookieHelper.createCookie(CookieType.REFRESH_TOKEN, cleanedRefreshToken);

    response.addCookie(accessTokenCookie);
    response.addCookie(refreshTokenCookie);

    return new ResponseEntity<>("Token refreshed successfully", HttpStatus.OK);
  }

  @Operation(
      summary = "Get current user",
      description = "Get current authenticated user details",
      tags = {"Authentication"})
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User is authenticated, details returned successfully",
            content = @Content),
        @ApiResponse(
            responseCode = "401",
            description = "User is not authenticated",
            content = @Content),
        @ApiResponse(
            responseCode = "406",
            description = "Something went wrong, message will be provided",
            content = @Content),
      })
  @SneakyThrows
  @GetMapping("/current-user")
  @PreAuthorize("@permissionEvaluator.hasRole('USER')")
  public ResponseEntity<UserDto> getCurrentUser(HttpServletRequest request) {
    String accessToken =
        cookieHelper.getCookie(request, CookieType.ACCESS_TOKEN).map(Cookie::getValue).orElse(null);
    String email = jwtTokenProvider.getEmail(accessToken);
    User user = userService.getUser(email);
    UserDto userDto = UserDto.fromUser(user);
    return new ResponseEntity<>(userDto, HttpStatus.OK);
  }
}
