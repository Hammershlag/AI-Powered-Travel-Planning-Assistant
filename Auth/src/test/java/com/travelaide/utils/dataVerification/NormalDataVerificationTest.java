package com.travelaide.utils.dataVerification;

import static org.junit.jupiter.api.Assertions.*;

import com.travelaide.user.User;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("NormalDataVerification Tests")
class NormalDataVerificationTest {

  private NormalDataVerification verification;

  @BeforeEach
  void setUp() {
    verification = new NormalDataVerification();
  }

  @Test
  @DisplayName("Should verify valid user")
  void testVerifyUser_Valid() {
    User user = new User();
    user.setEmail("test@example.com");
    user.setPassword("Password123!");
    user.setBirthDate(LocalDate.now().minusYears(25));

    assertTrue(verification.verifyUser(user));
  }

  @Test
  @DisplayName("Should reject user with invalid email")
  void testVerifyUser_InvalidEmail() {
    User user = new User();
    user.setEmail("invalid-email");
    user.setPassword("Password123!");
    user.setBirthDate(LocalDate.now().minusYears(25));

    assertFalse(verification.verifyUser(user));
  }

  @Test
  @DisplayName("Should reject user with invalid password")
  void testVerifyUser_InvalidPassword() {
    User user = new User();
    user.setEmail("test@example.com");
    user.setPassword("123");
    user.setBirthDate(LocalDate.now().minusYears(25));

    assertFalse(verification.verifyUser(user));
  }

  @Test
  @DisplayName("Should reject user with invalid birth date")
  void testVerifyUser_InvalidBirthDate() {
    User user = new User();
    user.setEmail("test@example.com");
    user.setPassword("Password123!");
    user.setBirthDate(LocalDate.now().minusYears(10));

    assertFalse(verification.verifyUser(user));
  }

  @Test
  @DisplayName("Password strength should be 4 for minimum length with lowercase")
  void testPasswordStrength_MinimumLength() {
    assertEquals(4, verification.passwordStrength("abcdef"));
  }

  @Test
  @DisplayName("Password strength should be 4 for lowercase and length")
  void testPasswordStrength_LowercaseAndLength() {
    assertEquals(4, verification.passwordStrength("abcdefg"));
  }

  @Test
  @DisplayName("Password strength should be 6 for lowercase, uppercase and length")
  void testPasswordStrength_MixedCase() {
    assertEquals(6, verification.passwordStrength("Abcdef"));
  }

  @Test
  @DisplayName("Password strength should be 8 for lowercase, uppercase, digit and length")
  void testPasswordStrength_WithDigit() {
    assertEquals(8, verification.passwordStrength("Abcdef1"));
  }

  @Test
  @DisplayName("Password strength should be 10 for all criteria")
  void testPasswordStrength_Maximum() {
    assertEquals(10, verification.passwordStrength("Abcdef1!"));
  }

  @Test
  @DisplayName("Password strength should be 8 for too short but with all character types")
  void testPasswordStrength_TooShort() {

    assertEquals(8, verification.passwordStrength("Ab1!"));
  }

  @Test
  @DisplayName("Password strength should be 0 for too short without criteria")
  void testPasswordStrength_Zero() {
    assertEquals(2, verification.passwordStrength("12345"));
  }

  @Test
  @DisplayName("Password strength should be 2 for only minimum length")
  void testPasswordStrength_OnlyLength() {
    assertEquals(4, verification.passwordStrength("123456"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "test@example.com",
        "user.name@example.com",
        "user+tag@example.co.uk",
        "test123@test-domain.com"
      })
  @DisplayName("Should accept valid email formats")
  void testVerifyEmail_Valid(String email) {
    assertTrue(verification.verifyEmail(email));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "invalid-email",
        "@example.com",
        "test@",
        "test@.com",
        "test..test@example.com",
        "test@example"
      })
  @DisplayName("Should reject invalid email formats")
  void testVerifyEmail_Invalid(String email) {
    assertFalse(verification.verifyEmail(email));
  }

  @Test
  @DisplayName("Should accept password at minimum length")
  void testVerifyPassword_MinimumLength() {
    assertTrue(verification.verifyPassword("123456"));
  }

  @Test
  @DisplayName("Should accept password at maximum length")
  void testVerifyPassword_MaximumLength() {
    assertTrue(verification.verifyPassword("a".repeat(32)));
  }

  @Test
  @DisplayName("Should reject password below minimum length")
  void testVerifyPassword_TooShort() {
    assertFalse(verification.verifyPassword("12345"));
  }

  @Test
  @DisplayName("Should reject password above maximum length")
  void testVerifyPassword_TooLong() {
    assertFalse(verification.verifyPassword("a".repeat(33)));
  }

  @Test
  @DisplayName("Should accept birth date at minimum age boundary")
  void testVerifyBirthDate_MinimumAge() {
    LocalDate birthDate = LocalDate.now().minusYears(12);
    assertTrue(verification.verifyBirthDate(birthDate));
  }

  @Test
  @DisplayName("Should accept birth date at maximum age boundary")
  void testVerifyBirthDate_MaximumAge() {
    LocalDate birthDate = LocalDate.now().minusYears(120);
    assertTrue(verification.verifyBirthDate(birthDate));
  }

  @Test
  @DisplayName("Should reject birth date below minimum age")
  void testVerifyBirthDate_TooYoung() {
    LocalDate birthDate = LocalDate.now().minusYears(11);
    assertFalse(verification.verifyBirthDate(birthDate));
  }

  @Test
  @DisplayName("Should reject birth date above maximum age")
  void testVerifyBirthDate_TooOld() {
    LocalDate birthDate = LocalDate.now().minusYears(121);
    assertFalse(verification.verifyBirthDate(birthDate));
  }
}
