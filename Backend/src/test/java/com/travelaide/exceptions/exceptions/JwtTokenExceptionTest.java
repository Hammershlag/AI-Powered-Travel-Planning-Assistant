package com.travelaide.exceptions.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JwtTokenExceptionTest {

  @Test
  @DisplayName("JwtTokenException should store message in exception")
  void jwtTokenExceptionStoresMessage() {
    String message = "invalid token";
    JwtTokenException ex = new JwtTokenException(message);

    assertEquals(message, ex.getMessage());
  }
}
