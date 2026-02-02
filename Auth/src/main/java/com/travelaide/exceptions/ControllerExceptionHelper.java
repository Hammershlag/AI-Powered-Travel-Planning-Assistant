package com.travelaide.exceptions;

import com.travelaide.exceptions.exceptions.JwtTokenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class ControllerExceptionHelper {

  @ExceptionHandler(AuthenticationException.class)
  @ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
  public ResponseEntity<ExceptionDetails> handleAuthenticationException(AuthenticationException e) {
    return ResponseEntity.status(406)
        .body(new ExceptionDetails(HttpStatus.NOT_ACCEPTABLE, e.getMessage()));
  }

  @ExceptionHandler(JwtTokenException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ResponseEntity<ExceptionDetails> handleJwtTokenException(JwtTokenException e) {
    return ResponseEntity.status(409)
        .body(new ExceptionDetails(HttpStatus.CONFLICT, e.getMessage()));
  }
}
