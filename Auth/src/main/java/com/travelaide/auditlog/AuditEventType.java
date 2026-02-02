package com.travelaide.auditlog;

import lombok.Getter;

@Getter
public enum AuditEventType {
  LOGIN,
  REGISTER,
  ACCOUNT_ACTIVATION,
  TOKEN_REFRESH,
  TOKEN_GENERATION,
  TOKEN_VALIDATION,
  TOKEN_CLEANUP,
  USER_CLEANUP
}
