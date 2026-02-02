package com.travelaide.auditlog;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Enumerated(EnumType.STRING)
  @Column(name = "event_type", nullable = false)
  private AuditEventType eventType;

  @Column(name = "user_email")
  private String userEmail;

  @Column(name = "ip_address")
  private String ipAddress;

  @Column(name = "success", nullable = false)
  private Boolean success;

  @Column(name = "failure_reason")
  private String failureReason;

  @Column(name = "additional_info", columnDefinition = "TEXT")
  private String additionalInfo;

  @Column(name = "timestamp", nullable = false)
  private LocalDateTime timestamp;
}
