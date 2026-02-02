package com.travelaide.auditlog.events;

import com.travelaide.auditlog.AuditLog;
import com.travelaide.auditlog.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventListener {

  private final AuditLogService auditLogService;
  private final Clock clock;

  @Async("auditExecutor")
  @EventListener
  public void handleAuditEvent(AuditEvent auditEvent) {
    try {
      AuditLog auditLog =
          AuditLog.builder()
              .eventType(auditEvent.getEventType())
              .userEmail(auditEvent.getUserEmail())
              .ipAddress(auditEvent.getIpAddress())
              .success(auditEvent.isSuccess())
              .failureReason(auditEvent.getFailureReason())
              .additionalInfo(auditEvent.getAdditionalInfo())
              .timestamp(LocalDateTime.now(clock))
              .build();

      auditLogService.save(auditLog);
    } catch (Exception e) {
      log.error(
          "Failed to save audit log for event: {} - user: {} - error: {}",
          auditEvent.getEventType(),
          auditEvent.getUserEmail(),
          e.getMessage(),
          e);
    }
  }
}
