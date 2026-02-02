package com.travelaide.utils.dataVerification;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.user.User;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("StrictDataVerification Tests")
class StrictDataVerificationTest {

  private StrictDataVerification verification;

  @BeforeEach
  void setUp() {
    verification = new StrictDataVerification();
  }

  @Test
  @DisplayName("Should verify valid user")
  void testVerifyUser_Valid() {
    User user = new User();
    user.setEmail("test@example.com");
    user.setPassword("Password123!");
    user.setBirthDate(LocalDate.now().minusYears(30));

    assertTrue(verification.verifyUser(user));
  }

  @Test
  @DisplayName("Should reject user below minimum age (18)")
  void testVerifyUser_BelowMinimumAge() {
    User user = new User();
    user.setEmail("test@example.com");
    user.setPassword("Password123!");
    user.setBirthDate(LocalDate.now().minusYears(17));

    assertFalse(verification.verifyUser(user));
  }

  @Test
  @DisplayName("Should reject user with short password (less than 8 chars)")
  void testVerifyUser_ShortPassword() {
    User user = new User();
    user.setEmail("test@example.com");
    user.setPassword("Pass1!");
    user.setBirthDate(LocalDate.now().minusYears(30));

    assertFalse(verification.verifyUser(user));
  }

  @Test
  @DisplayName("Should accept password at minimum length (8)")
  void testVerifyPassword_MinimumLength() {
    assertTrue(verification.verifyPassword("12345678"));
  }

  @Test
  @DisplayName("Should accept password at maximum length (64)")
  void testVerifyPassword_MaximumLength() {
    assertTrue(verification.verifyPassword("a".repeat(64)));
  }

  @Test
  @DisplayName("Should reject password below minimum length")
  void testVerifyPassword_TooShort() {
    assertFalse(verification.verifyPassword("1234567"));
  }

  @Test
  @DisplayName("Should reject password above maximum length")
  void testVerifyPassword_TooLong() {
    assertFalse(verification.verifyPassword("a".repeat(65)));
  }

  @Test
  @DisplayName("Should accept birth date at minimum age boundary (18)")
  void testVerifyBirthDate_MinimumAge() {
    LocalDate birthDate = LocalDate.now().minusYears(18);
    assertTrue(verification.verifyBirthDate(birthDate));
  }

  @Test
  @DisplayName("Should accept birth date at maximum age boundary (80)")
  void testVerifyBirthDate_MaximumAge() {
    LocalDate birthDate = LocalDate.now().minusYears(80);
    assertTrue(verification.verifyBirthDate(birthDate));
  }

  @Test
  @DisplayName("Should reject birth date below minimum age")
  void testVerifyBirthDate_TooYoung() {
    LocalDate birthDate = LocalDate.now().minusYears(17);
    assertFalse(verification.verifyBirthDate(birthDate));
  }

  @Test
  @DisplayName("Should reject birth date above maximum age")
  void testVerifyBirthDate_TooOld() {
    LocalDate birthDate = LocalDate.now().minusYears(81);
    assertFalse(verification.verifyBirthDate(birthDate));
  }

  @Test
  @DisplayName("Password strength calculation should match NormalDataVerification")
  void testPasswordStrength_Consistency() {
    NormalDataVerification normal = new NormalDataVerification();

    assertEquals(normal.passwordStrength("Abcdef1!"), verification.passwordStrength("Abcdef1!"));
  }
}
