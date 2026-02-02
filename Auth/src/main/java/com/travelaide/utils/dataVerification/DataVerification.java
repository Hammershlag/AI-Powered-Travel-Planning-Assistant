package com.travelaide.utils.dataVerification;

import com.travelaide.user.User;

import java.time.LocalDate;

public interface DataVerification {

  boolean verifyUser(User user);

  int passwordStrength(String password);

  boolean verifyEmail(String email);

  boolean verifyPassword(String password);

  boolean verifyBirthDate(LocalDate birthDate);
}
