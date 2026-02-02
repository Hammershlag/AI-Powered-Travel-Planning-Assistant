package com.travelaide.auth;

import com.travelaide.exceptions.exceptions.AuthenticationException;
import com.travelaide.exceptions.exceptions.JwtTokenException;
import jakarta.servlet.http.HttpServletRequest;

import javax.security.auth.login.LoginException;

public interface AuthService {

  JwtAuthResponse login(LoginDto loginDto, HttpServletRequest request)
      throws LoginException, AuthenticationException;

  String refreshToken(String refreshToken, HttpServletRequest request)
      throws JwtTokenException, AuthenticationException;
}
