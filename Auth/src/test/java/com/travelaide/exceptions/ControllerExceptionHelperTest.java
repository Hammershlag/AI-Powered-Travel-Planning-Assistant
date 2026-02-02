package com.travelaide.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.travelaide.exceptions.exceptions.JwtTokenException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;

class ControllerExceptionHelperTest {

  private final ControllerExceptionHelper helper = new ControllerExceptionHelper();

  @Test
  @DisplayName("handleAuthenticationException returns 406 and message")
  void handleAuthenticationException() {
    AuthenticationException authEx = new AuthenticationException("bad creds") {};

    ResponseEntity<ExceptionDetails> resp = helper.handleAuthenticationException(authEx);

    assertEquals(406, resp.getStatusCode().value());
    ExceptionDetails body = resp.getBody();
    assertNotNull(body);
    assertEquals("bad creds", body.getErrorMessage());
    assertEquals(org.springframework.http.HttpStatus.NOT_ACCEPTABLE, body.getStatus());
  }

  @Test
  @DisplayName("handleJwtTokenException returns 409 and message")
  void handleJwtTokenException() {
    JwtTokenException jwtEx = new JwtTokenException("token conflict");

    ResponseEntity<ExceptionDetails> resp = helper.handleJwtTokenException(jwtEx);

    assertEquals(409, resp.getStatusCode().value());
    ExceptionDetails body = resp.getBody();
    assertNotNull(body);
    assertEquals("token conflict", body.getErrorMessage());
    assertEquals(org.springframework.http.HttpStatus.CONFLICT, body.getStatus());
  }
}
