package com.travelaide.auditlog.events;

import com.travelaide.auditlog.AuditEventType;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditEvent {
  private AuditEventType eventType;
  private String userEmail;
  private String ipAddress;
  private String userAgent;
  private boolean success;
  private String failureReason;
  private String additionalInfo;

  public static AuditEvent success(
      AuditEventType eventType, String userEmail, HttpServletRequest request) {
    return success(eventType, userEmail, request, null);
  }

  public static AuditEvent success(
      AuditEventType eventType,
      String userEmail,
      HttpServletRequest request,
      String additionalInfo) {
    return new AuditEvent(
        eventType,
        userEmail,
        getClientIpAddress(request),
        getUserAgent(request),
        true,
        null,
        additionalInfo);
  }

  public static AuditEvent failure(
      AuditEventType eventType,
      String userEmail,
      HttpServletRequest request,
      String failureReason) {
    return failure(eventType, userEmail, request, failureReason, null);
  }

  public static AuditEvent failure(
      AuditEventType eventType,
      String userEmail,
      HttpServletRequest request,
      String failureReason,
      String additionalInfo) {
    return new AuditEvent(
        eventType,
        userEmail,
        getClientIpAddress(request),
        getUserAgent(request),
        false,
        failureReason,
        additionalInfo);
  }

  private static String getClientIpAddress(HttpServletRequest request) {
    if (request == null) {
      return "unknown";
    }

    String[] headerNames = {
      "X-Forwarded-For",
      "Proxy-Client-IP",
      "WL-Proxy-Client-IP",
      "HTTP_CLIENT_IP",
      "HTTP_X_FORWARDED_FOR"
    };

    for (String headerName : headerNames) {
      String ip = request.getHeader(headerName);
      if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
        if (ip.contains(",")) {
          ip = ip.split(",")[0].trim();
        }
        return ip;
      }
    }

    return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
  }

  private static String getUserAgent(HttpServletRequest request) {
    return request != null ? request.getHeader("User-Agent") : null;
  }
}
