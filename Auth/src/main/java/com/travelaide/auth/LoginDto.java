package com.travelaide.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "LoginDto", description = "Data transfer object for login")
public class LoginDto {

  @Schema(name = "email", description = "Email of the user", example = "user@email.com")
  private String email;

  @Schema(name = "password", description = "Password of the user", example = "password123")
  private String password;
}
