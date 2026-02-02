package com.travelaide.activation.token;

import com.travelaide.auditlog.AuditLogFacade;
import com.travelaide.user.Status;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivationTokenService {

  private final ActivationTokenRepository activationTokenRepository;
  private final AuditLogFacade auditLogFacade;
  private final Clock clock;

  @Value("${base-url}")
  private String baseUrl;

  @Transactional
  public String generateToken(String email, HttpServletRequest request) {
    try {
      ActivationToken activationToken =
          ActivationToken.builder()
              .email(email)
              .expirationDate(LocalDateTime.now(clock).plusMinutes(15))
              .build();
      activationToken = activationTokenRepository.save(activationToken);

      auditLogFacade.logSuccessfulTokenGeneration(
          email, request, "Token expires at: " + activationToken.getExpirationDate());

      return activationToken.getToken();
    } catch (Exception e) {
      auditLogFacade.logFailedTokenGeneration(email, request, e.getMessage());
      throw e;
    }
  }

  @Transactional(readOnly = true)
  public boolean validateToken(String token, HttpServletRequest request) {
    try {
      boolean isValid =
          activationTokenRepository.existsByToken(token)
              && LocalDateTime.now(clock)
                  .isBefore(
                      activationTokenRepository.findById(token).orElseThrow().getExpirationDate());

      if (isValid) {
        String email = activationTokenRepository.findById(token).orElseThrow().getEmail();
        auditLogFacade.logSuccessfulTokenValidation(email, request, "Token: " + token);
      } else {
        String email =
            activationTokenRepository
                .findById(token)
                .map(ActivationToken::getEmail)
                .orElse("unknown");
        auditLogFacade.logFailedTokenValidation(email, request, "Token expired or not found");
      }

      return isValid;
    } catch (Exception e) {
      auditLogFacade.logFailedTokenValidation("unknown", request, e.getMessage());
      return false;
    }
  }

  public String generateLink(String token) {
    return baseUrl + "/api/auth/validate/new-user/" + token;
  }

  @Transactional
  public boolean activateAccount(String activationToken, HttpServletRequest request) {
    String email = "unknown";
    try {
      boolean isValid =
          activationTokenRepository.existsByToken(activationToken)
              && LocalDateTime.now(clock)
                  .isBefore(
                      activationTokenRepository
                          .findById(activationToken)
                          .orElseThrow()
                          .getExpirationDate());

      if (isValid) {
        ActivationToken token = activationTokenRepository.findById(activationToken).orElseThrow();
        email = token.getEmail();

        int updated = activationTokenRepository.activateUserByToken(activationToken, Status.ACTIVE);
        activationTokenRepository.deleteActivationTokenByToken(activationToken);

        if (updated > 0) {
          auditLogFacade.logSuccessfulAccountActivation(
              email, request, "Account activated successfully");
          return true;
        } else {
          auditLogFacade.logFailedAccountActivation(email, request, "No user found to activate");
          return false;
        }
      } else {
        ActivationToken token = activationTokenRepository.findById(activationToken).orElse(null);
        if (token != null) {
          email = token.getEmail();
        }
        auditLogFacade.logFailedAccountActivation(email, request, "Invalid or expired token");
        return false;
      }
    } catch (Exception e) {
      auditLogFacade.logFailedAccountActivation(email, request, e.getMessage());
      return false;
    }
  }

  public int removeExpiredTokens(LocalDateTime now) {
    try {
      List<String> expiredEmails = activationTokenRepository.findEmailsForExpiredTokens(now);
      int expiredCount = activationTokenRepository.countExpiredTokens(now);

      if (expiredCount > 0) {
        int deletedCount = activationTokenRepository.deleteTokensExpiredAfter(now);

        String cleanupInfo =
            String.format(
                "Removed %d expired tokens. Emails: %s",
                deletedCount, String.join(", ", expiredEmails));

        auditLogFacade.logTokenCleanup(cleanupInfo);

        log.info("Removed {} expired activation tokens", deletedCount);
        return deletedCount;
      }

      return 0;
    } catch (Exception e) {
      auditLogFacade.logTokenCleanup("Failed to remove expired tokens: " + e.getMessage());
      log.error("Error removing expired tokens", e);
      throw e;
    }
  }

  public int deleteUsersForExpiredTokens(LocalDateTime now) {
    try {
      int deletedCount = activationTokenRepository.deleteUsersForExpiredTokens(now);

      if (deletedCount > 0) {
        String cleanupInfo =
            String.format("Deleted %d users with expired activation tokens", deletedCount);
        auditLogFacade.logUserCleanup(cleanupInfo);
        log.info("Deleted {} users with expired activation tokens", deletedCount);
      }

      return deletedCount;
    } catch (Exception e) {
      auditLogFacade.logUserCleanup("Failed to delete users for expired tokens: " + e.getMessage());
      log.error("Error deleting users for expired tokens", e);
      throw e;
    }
  }
}
