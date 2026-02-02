package com.travelaide.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Schema(
    name = "JwtAuthResponse",
    description = "Data transfer object for JWT authentication response")
public class JwtAuthResponse {

  @Schema(
      name = "accessToken",
      description =
          "Access token for user to use as authorization.\n"
              + "Returned as null when refreshing verificationToken",
      example = "someAccessToken")
  private final String accessToken;

  @Schema(
      name = "refreshToken",
      description =
          "Refresh token for user to refresh the accessToken or verificationToken.\n"
              + "Returned as null when refreshing any type of token",
      example = "someRefreshToken")
  private final String refreshToken;

  @Schema(
      name = "tokenType",
      description = "Type of the token, always set to Bearer",
      example = "Bearer")
  private String tokenType = "Bearer";
}
