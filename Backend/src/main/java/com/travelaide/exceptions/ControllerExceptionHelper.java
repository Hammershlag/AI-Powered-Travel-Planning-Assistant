package com.travelaide.exceptions;

import com.travelaide.exceptions.exceptions.JwtTokenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class ControllerExceptionHelper {
  @ExceptionHandler(JwtTokenException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ResponseEntity<ExceptionDetails> handleJwtTokenException(JwtTokenException e) {
    return ResponseEntity.status(409)
        .body(new ExceptionDetails(HttpStatus.CONFLICT, e.getMessage()));
  }
}
