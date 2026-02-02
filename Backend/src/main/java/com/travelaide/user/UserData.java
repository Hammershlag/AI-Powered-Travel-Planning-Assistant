package com.travelaide.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Locale;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserData {

  private String email;

  private String firstName;

  private Locale language;
}
