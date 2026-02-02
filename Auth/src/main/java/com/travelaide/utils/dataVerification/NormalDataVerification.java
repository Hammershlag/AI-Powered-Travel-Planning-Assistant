package com.travelaide.utils.dataVerification;

import com.travelaide.user.User;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Component
public class NormalDataVerification implements DataVerification {

  private static final int MIN_AGE = 12;
  private static final int MAX_AGE = 120;

  private static final int MIN_PASSWORD_LENGTH = 6;
  private static final int MAX_PASSWORD_LENGTH = 32;

  @Override
  public boolean verifyUser(User user) {
    if (!verifyEmail(user.getEmail())) return false;
    if (!verifyPassword(user.getPassword())) return false;
    return verifyBirthDate(user.getBirthDate());
  }

  @Override
  public int passwordStrength(String password) {
    int strength = 0;
    if (password.length() >= MIN_PASSWORD_LENGTH) strength += 2;
    if (password.matches(".*[a-z].*")) strength += 2;
    if (password.matches(".*[A-Z].*")) strength += 2;
    if (password.matches(".*[0-9].*")) strength += 2;
    if (password.matches(".*[!@#$%^&*()].*")) strength += 2;
    return Math.min(strength, 10);
  }

  @Override
  public boolean verifyEmail(String email) {
    String emailRegex =
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    Pattern pattern = Pattern.compile(emailRegex);
    return pattern.matcher(email).matches();
  }

  @Override
  public boolean verifyPassword(
      String password) {
    return password.length() >= MIN_PASSWORD_LENGTH && password.length() <= MAX_PASSWORD_LENGTH;
  }

  @Override
  public boolean verifyBirthDate(LocalDate birthDate) {
    if (birthDate.isAfter(LocalDateTime.now().minusYears(MIN_AGE).toLocalDate())) return false;
    return !birthDate.isBefore(LocalDateTime.now().minusYears(MAX_AGE).toLocalDate());
  }
}
