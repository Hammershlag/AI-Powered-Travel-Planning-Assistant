package com.travelaide.auditlog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

  private final AuditLogRepository auditLogRepository;

  public void save(AuditLog auditLog) {
    if (auditLog == null) {
      log.warn("Attempted to save a null audit log entry");
      return;
    }

    auditLogRepository.save(auditLog);
  }
}
