package com.travelaide.exceptions.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuthenticationExceptionTest {

  @Test
  @DisplayName("AuthenticationException should store message in exception")
  void authenticationExceptionStoresMessage() {
    String message = "auth failed";
    AuthenticationException ex = new AuthenticationException(message);

    assertEquals(message, ex.getMessage());
  }
}
