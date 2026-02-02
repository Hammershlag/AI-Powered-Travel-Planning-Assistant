package com.travelaide.activation.token;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.travelaide.auditlog.AuditLogFacade;
import com.travelaide.user.Status;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ActivationTokenServiceTest {

  @Mock private ActivationTokenRepository repo;
  @Mock private AuditLogFacade audit;
  @Mock private Clock clock;

  @InjectMocks private ActivationTokenService service;

  @BeforeEach
  void setup() {
    Instant fixed = Instant.parse("2025-01-01T00:00:00Z");
    lenient().when(clock.instant()).thenReturn(fixed);
    lenient().when(clock.getZone()).thenReturn(ZoneId.of("UTC"));

    ReflectionTestUtils.setField(service, "baseUrl", "http://localhost:8080");
  }

  @Test
  void generateToken_shouldReturnTokenAndLogSuccess() {
    HttpServletRequest req = mock(HttpServletRequest.class);
    ActivationToken saved =
        ActivationToken.builder()
            .token("t123")
            .email("u@e.com")
            .expirationDate(LocalDateTime.now(clock).plusMinutes(15))
            .build();
    when(repo.save(any())).thenReturn(saved);

    String out = service.generateToken("u@e.com", req);

    assertThat(out).isEqualTo("t123");
    verify(audit).logSuccessfulTokenGeneration(eq("u@e.com"), eq(req), anyString());
  }

  @Test
  void generateToken_whenRepoThrows_shouldLogFailureAndRethrow() {
    HttpServletRequest req = mock(HttpServletRequest.class);
    when(repo.save(any())).thenThrow(new RuntimeException("DB error"));

    assertThatThrownBy(() -> service.generateToken("x@y", req))
        .isInstanceOf(RuntimeException.class)
        .hasMessage("DB error");

    verify(audit).logFailedTokenGeneration(eq("x@y"), eq(req), eq("DB error"));
  }

  @Test
  void validateToken_valid_shouldReturnTrue() {
    ActivationToken t =
        ActivationToken.builder()
            .token("a1")
            .email("e@f")
            .expirationDate(LocalDateTime.now(clock).plusMinutes(5))
            .build();

    when(repo.existsByToken("a1")).thenReturn(true);
    when(repo.findById("a1")).thenReturn(Optional.of(t));

    boolean res = service.validateToken("a1", mock(HttpServletRequest.class));
    assertThat(res).isTrue();

    verify(audit).logSuccessfulTokenValidation(eq("e@f"), any(), anyString());
  }

  @Test
  void validateToken_expired_shouldReturnFalse() {
    ActivationToken t =
        ActivationToken.builder()
            .token("e1")
            .email("expired@u")
            .expirationDate(LocalDateTime.now(clock).minusMinutes(1))
            .build();

    when(repo.existsByToken("e1")).thenReturn(true);
    when(repo.findById("e1")).thenReturn(Optional.of(t));

    boolean res = service.validateToken("e1", mock(HttpServletRequest.class));
    assertThat(res).isFalse();

    verify(audit).logFailedTokenValidation(eq("expired@u"), any(), anyString());
  }

  @Test
  void validateToken_repoThrows_shouldReturnFalseAndLogFailure() {
    when(repo.existsByToken("xx")).thenThrow(new RuntimeException("boom"));

    boolean res = service.validateToken("xx", mock(HttpServletRequest.class));
    assertThat(res).isFalse();

    verify(audit).logFailedTokenValidation(eq("unknown"), any(), eq("boom"));
  }

  @Test
  void generateLink_shouldReturnCorrectUrl() {
    assertThat(service.generateLink("xyz"))
        .isEqualTo("http://localhost:8080/api/auth/validate/new-user/xyz");
  }

  @Test
  void activateAccount_validAndUserUpdated_shouldReturnTrue() {
    ActivationToken t =
        ActivationToken.builder()
            .token("z1")
            .email("good@u")
            .expirationDate(LocalDateTime.now(clock).plusMinutes(5))
            .build();

    when(repo.existsByToken("z1")).thenReturn(true);
    when(repo.findById("z1")).thenReturn(Optional.of(t));
    when(repo.activateUserByToken("z1", Status.ACTIVE)).thenReturn(1);

    boolean res = service.activateAccount("z1", mock(HttpServletRequest.class));

    assertThat(res).isTrue();
    verify(repo).deleteActivationTokenByToken("z1");
    verify(audit).logSuccessfulAccountActivation(eq("good@u"), any(), anyString());
  }

  @Test
  void activateAccount_validButNoUserUpdated_shouldReturnFalseAndLogFailed() {
    ActivationToken t =
        ActivationToken.builder()
            .token("z2")
            .email("none@u")
            .expirationDate(LocalDateTime.now(clock).plusMinutes(5))
            .build();

    when(repo.existsByToken("z2")).thenReturn(true);
    when(repo.findById("z2")).thenReturn(Optional.of(t));
    when(repo.activateUserByToken("z2", Status.ACTIVE)).thenReturn(0);

    boolean res = service.activateAccount("z2", mock(HttpServletRequest.class));

    assertThat(res).isFalse();
    verify(audit).logFailedAccountActivation(eq("none@u"), any(), eq("No user found to activate"));
  }

  @Test
  void activateAccount_expired_shouldReturnFalse() {
    ActivationToken t =
        ActivationToken.builder()
            .token("exp")
            .email("late@u")
            .expirationDate(LocalDateTime.now(clock).minusMinutes(1))
            .build();

    when(repo.existsByToken("exp")).thenReturn(true);
    when(repo.findById("exp")).thenReturn(Optional.of(t));

    boolean res = service.activateAccount("exp", mock(HttpServletRequest.class));

    assertThat(res).isFalse();
    verify(audit).logFailedAccountActivation(eq("late@u"), any(), eq("Invalid or expired token"));
  }

  @Test
  void activateAccount_repoThrows_shouldLogAndReturnFalse() {
    when(repo.existsByToken("bad")).thenThrow(new RuntimeException("err"));

    boolean res = service.activateAccount("bad", mock(HttpServletRequest.class));

    assertThat(res).isFalse();
    verify(audit).logFailedAccountActivation(eq("unknown"), any(), eq("err"));
  }

  @Test
  void removeExpiredTokens_whenExpiredExist_shouldDeleteAndLog() {
    LocalDateTime now = LocalDateTime.now(clock);

    when(repo.countExpiredTokens(now)).thenReturn(2);
    when(repo.findEmailsForExpiredTokens(now)).thenReturn(List.of("a@b", "c@d"));
    when(repo.deleteTokensExpiredAfter(now)).thenReturn(2);

    int out = service.removeExpiredTokens(now);
    assertThat(out).isEqualTo(2);

    verify(audit).logTokenCleanup(contains("Removed 2 expired tokens"));
  }

  @Test
  void removeExpiredTokens_noExpired_shouldReturnZero() {
    LocalDateTime now = LocalDateTime.now(clock);
    when(repo.countExpiredTokens(now)).thenReturn(0);

    int out = service.removeExpiredTokens(now);

    assertThat(out).isZero();
    verify(audit, never()).logTokenCleanup(any());
  }

  @Test
  void removeExpiredTokens_repoThrows_shouldLogAndRethrow() {
    LocalDateTime now = LocalDateTime.now(clock);

    when(repo.countExpiredTokens(now)).thenThrow(new RuntimeException("x"));

    assertThatThrownBy(() -> service.removeExpiredTokens(now)).isInstanceOf(RuntimeException.class);

    verify(audit).logTokenCleanup(eq("Failed to remove expired tokens: x"));
  }

  @Test
  void deleteUsersForExpiredTokens_shouldLogAndReturnCount() {
    LocalDateTime now = LocalDateTime.now(clock);
    when(repo.deleteUsersForExpiredTokens(now)).thenReturn(3);

    int out = service.deleteUsersForExpiredTokens(now);
    assertThat(out).isEqualTo(3);

    verify(audit).logUserCleanup(contains("Deleted 3 users"));
  }

  @Test
  void deleteUsersForExpiredTokens_zero_shouldNotLog() {
    LocalDateTime now = LocalDateTime.now(clock);
    when(repo.deleteUsersForExpiredTokens(now)).thenReturn(0);

    int out = service.deleteUsersForExpiredTokens(now);
    assertThat(out).isZero();

    verify(audit, never()).logUserCleanup(any());
  }

  @Test
  void deleteUsersForExpiredTokens_repoThrows_shouldLogAndThrow() {
    LocalDateTime now = LocalDateTime.now(clock);
    when(repo.deleteUsersForExpiredTokens(now)).thenThrow(new RuntimeException("rip"));

    assertThatThrownBy(() -> service.deleteUsersForExpiredTokens(now))
        .isInstanceOf(RuntimeException.class);

    verify(audit).logUserCleanup(eq("Failed to delete users for expired tokens: rip"));
  }
}
