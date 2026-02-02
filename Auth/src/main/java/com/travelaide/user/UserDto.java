package com.travelaide.user;

import com.travelaide.user.role.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Set;

@Schema(name = "UserDto", description = "Data transfer object for user")
public record UserDto(
    @Schema(name = "email", description = "Email of the user", example = "email@test.com")
        String email,
    @Schema(
            name = "password",
            description =
                "Password of the user, should be considered 'strong'. "
                    + "Returned as '********' when getting user",
            example = "Password123!")
        String password,
    @Schema(name = "firstName", description = "First name of the user", example = "John")
        String firstName,
    @Schema(
            name = "birthDate",
            description = "Birth date of the user",
            example = "2000-02-15",
            type = "string",
            format = "date")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate birthDate,
    @Schema(name = "country", description = "Country of the user", example = "Poland")
        String country,
    @Schema(name = "language", description = "Language of the user", example = "en")
        String language,
    @Schema(name = "status", description = "Account status", example = "ACTIVE") Status status,
    @Schema(
            name = "roles",
            description =
                "Roles of the user. Ignored on registration or in any POST or PUT methods",
            example = "[{\"roleId\": 1, \"name\": \"ROLE_USER\"}]")
        Set<Role> roles) {

  public static UserDto fromUser(User user) {
    return new UserDto(
        user.getEmail(),
        "",
        user.getFirstName(),
        user.getBirthDate(),
        user.getCountry(),
        user.getLanguage().toLanguageTag(),
        user.getStatus(),
        user.getRoles());
  }
}
