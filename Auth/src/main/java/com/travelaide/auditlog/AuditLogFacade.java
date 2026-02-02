package com.travelaide.auditlog;

import com.travelaide.auditlog.events.AuditEvent;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditLogFacade {

  private final ApplicationEventPublisher eventPublisher;

  public void logSuccessfulLogin(String userEmail, HttpServletRequest request) {
    eventPublisher.publishEvent(AuditEvent.success(AuditEventType.LOGIN, userEmail, request));
  }

  public void logFailedLogin(String userEmail, HttpServletRequest request, String failureReason) {
    eventPublisher.publishEvent(
        AuditEvent.failure(AuditEventType.LOGIN, userEmail, request, failureReason));
  }

  public void logSuccessfulRegistration(
      String userEmail, HttpServletRequest request, String additionalInfo) {
    eventPublisher.publishEvent(
        AuditEvent.success(AuditEventType.REGISTER, userEmail, request, additionalInfo));
  }

  public void logFailedRegistration(
      String userEmail, HttpServletRequest request, String failureReason) {
    eventPublisher.publishEvent(
        AuditEvent.failure(AuditEventType.REGISTER, userEmail, request, failureReason));
  }

  public void logSuccessfulAccountActivation(
      String userEmail, HttpServletRequest request, String additionalInfo) {
    eventPublisher.publishEvent(
        AuditEvent.success(AuditEventType.ACCOUNT_ACTIVATION, userEmail, request, additionalInfo));
  }

  public void logFailedAccountActivation(
      String userEmail, HttpServletRequest request, String failureReason) {
    eventPublisher.publishEvent(
        AuditEvent.failure(AuditEventType.ACCOUNT_ACTIVATION, userEmail, request, failureReason));
  }

  public void logSuccessfulTokenRefresh(String userEmail, HttpServletRequest request) {
    eventPublisher.publishEvent(
        AuditEvent.success(AuditEventType.TOKEN_REFRESH, userEmail, request));
  }

  public void logFailedTokenRefresh(
      String userEmail, HttpServletRequest request, String failureReason) {
    eventPublisher.publishEvent(
        AuditEvent.failure(AuditEventType.TOKEN_REFRESH, userEmail, request, failureReason));
  }

  public void logSuccessfulTokenGeneration(
      String userEmail, HttpServletRequest request, String additionalInfo) {
    eventPublisher.publishEvent(
        AuditEvent.success(AuditEventType.TOKEN_GENERATION, userEmail, request, additionalInfo));
  }

  public void logFailedTokenGeneration(
      String userEmail, HttpServletRequest request, String failureReason) {
    eventPublisher.publishEvent(
        AuditEvent.failure(AuditEventType.TOKEN_GENERATION, userEmail, request, failureReason));
  }

  public void logSuccessfulTokenValidation(
      String userEmail, HttpServletRequest request, String additionalInfo) {
    eventPublisher.publishEvent(
        AuditEvent.success(AuditEventType.TOKEN_VALIDATION, userEmail, request, additionalInfo));
  }

  public void logFailedTokenValidation(
      String userEmail, HttpServletRequest request, String failureReason) {
    eventPublisher.publishEvent(
        AuditEvent.failure(AuditEventType.TOKEN_VALIDATION, userEmail, request, failureReason));
  }

  public void logTokenCleanup(String cleanupInfo) {
    eventPublisher.publishEvent(
        AuditEvent.failure(
            AuditEventType.TOKEN_CLEANUP, "SYSTEM", null, "Bulk token cleanup", cleanupInfo));
  }

  public void logUserCleanup(String cleanupInfo) {
    eventPublisher.publishEvent(
        AuditEvent.failure(
            AuditEventType.USER_CLEANUP,
            "SYSTEM",
            null,
            "Bulk user cleanup for expired tokens",
            cleanupInfo));
  }
}
