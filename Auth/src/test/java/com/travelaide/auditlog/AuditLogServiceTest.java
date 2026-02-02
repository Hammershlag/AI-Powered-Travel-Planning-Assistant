package com.travelaide.auditlog;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

class AuditLogServiceTest {

  @Test
  void save_shouldPersistAuditLog() {
    AuditLogRepository repository = mock(AuditLogRepository.class);
    AuditLogService service = new AuditLogService(repository);

    AuditLog logEntry = new AuditLog();
    service.save(logEntry);

    verify(repository).save(logEntry);
  }

  @Test
  void save_nullAuditLog_shouldNotPersist() {
    AuditLogRepository repository = mock(AuditLogRepository.class);
    AuditLogService service = new AuditLogService(repository);

    service.save(null);

    verify(repository, never()).save(any());
  }
}
