package com.travelaide.auditlog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.travelaide.auditlog.events.AuditEvent;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

class AuditLogFacadeTest {

  private ApplicationEventPublisher publisher;
  private AuditLogFacade facade;
  private HttpServletRequest request;

  @BeforeEach
  void setup() {
    publisher = mock(ApplicationEventPublisher.class);
    request = mock(HttpServletRequest.class);
    facade = new AuditLogFacade(publisher);
  }

  private AuditEvent captureEvent() {
    ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
    verify(publisher).publishEvent(captor.capture());
    return captor.getValue();
  }

  @Test
  void logSuccessfulLogin_publishesCorrectEvent() {
    facade.logSuccessfulLogin("user@example.com", request);

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.LOGIN);
    assertThat(event.isSuccess()).isTrue();
    assertThat(event.getUserEmail()).isEqualTo("user@example.com");
  }

  @Test
  void logFailedLogin_publishesCorrectEvent() {
    facade.logFailedLogin("user@example.com", request, "bad password");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.LOGIN);
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getFailureReason()).isEqualTo("bad password");
  }

  @Test
  void logSuccessfulRegistration_publishesCorrectEvent() {
    facade.logSuccessfulRegistration("user@example.com", request, "extra");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.REGISTER);
    assertThat(event.isSuccess()).isTrue();
    assertThat(event.getAdditionalInfo()).isEqualTo("extra");
  }

  @Test
  void logFailedRegistration_publishesCorrectEvent() {
    facade.logFailedRegistration("user@example.com", request, "email taken");

    AuditEvent event = captureEvent();
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.REGISTER);
    assertThat(event.getFailureReason()).isEqualTo("email taken");
  }

  @Test
  void logSuccessfulAccountActivation_publishesCorrectEvent() {
    facade.logSuccessfulAccountActivation("user@example.com", request, "activated");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.ACCOUNT_ACTIVATION);
    assertThat(event.isSuccess()).isTrue();
    assertThat(event.getAdditionalInfo()).isEqualTo("activated");
  }

  @Test
  void logFailedAccountActivation_publishesCorrectEvent() {
    facade.logFailedAccountActivation("user@example.com", request, "token invalid");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.ACCOUNT_ACTIVATION);
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getFailureReason()).isEqualTo("token invalid");
  }

  @Test
  void logSuccessfulTokenRefresh_publishesCorrectEvent() {
    facade.logSuccessfulTokenRefresh("user@example.com", request);

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.TOKEN_REFRESH);
    assertThat(event.isSuccess()).isTrue();
  }

  @Test
  void logFailedTokenRefresh_publishesCorrectEvent() {
    facade.logFailedTokenRefresh("user@example.com", request, "expired");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.TOKEN_REFRESH);
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getFailureReason()).isEqualTo("expired");
  }

  @Test
  void logSuccessfulTokenGeneration_publishesCorrectEvent() {
    facade.logSuccessfulTokenGeneration("user@example.com", request, "info");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.TOKEN_GENERATION);
    assertThat(event.isSuccess()).isTrue();
    assertThat(event.getAdditionalInfo()).isEqualTo("info");
  }

  @Test
  void logFailedTokenGeneration_publishesCorrectEvent() {
    facade.logFailedTokenGeneration("user@example.com", request, "jwt error");

    AuditEvent event = captureEvent();
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getFailureReason()).isEqualTo("jwt error");
  }

  @Test
  void logSuccessfulTokenValidation_publishesCorrectEvent() {
    facade.logSuccessfulTokenValidation("user@example.com", request, "validated");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.TOKEN_VALIDATION);
    assertThat(event.isSuccess()).isTrue();
    assertThat(event.getAdditionalInfo()).isEqualTo("validated");
  }

  @Test
  void logFailedTokenValidation_publishesCorrectEvent() {
    facade.logFailedTokenValidation("user@example.com", request, "tampered");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.TOKEN_VALIDATION);
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getFailureReason()).isEqualTo("tampered");
  }

  @Test
  void logTokenCleanup_publishesCorrectEvent() {
    facade.logTokenCleanup("cleanup");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.TOKEN_CLEANUP);
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getUserEmail()).isEqualTo("SYSTEM");
    assertThat(event.getAdditionalInfo()).isEqualTo("cleanup");
  }

  @Test
  void logUserCleanup_publishesCorrectEvent() {
    facade.logUserCleanup("cleanup-users");

    AuditEvent event = captureEvent();
    assertThat(event.getEventType()).isEqualTo(AuditEventType.USER_CLEANUP);
    assertThat(event.isSuccess()).isFalse();
    assertThat(event.getUserEmail()).isEqualTo("SYSTEM");
    assertThat(event.getAdditionalInfo()).isEqualTo("cleanup-users");
  }
}
