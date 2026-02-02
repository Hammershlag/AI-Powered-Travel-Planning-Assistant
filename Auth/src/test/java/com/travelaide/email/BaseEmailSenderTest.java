package com.travelaide.email;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import jakarta.mail.MessagingException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BaseEmailSenderTest {

  @Mock private EmailService emailService;

  private TestEmailSender testEmailSender;

  private static final String SENDER_EMAIL = "noreply@travelaide.com";
  private static final String RECIPIENT_EMAIL = "user@example.com";
  private static final String SUBJECT = "Test Email Subject";
  private static final String TEMPLATE_NAME = "test-template";

  private static class TestEmailSender extends BaseEmailSender {

    private final String sender;
    private final String subject;
    private final String templateName;

    public TestEmailSender(
        EmailService emailService, String sender, String subject, String templateName) {
      super(emailService);
      this.sender = sender;
      this.subject = subject;
      this.templateName = templateName;
    }

    @Override
    protected String getSender() {
      return sender;
    }

    @Override
    protected String getSubject() {
      return subject;
    }

    @Override
    protected String getTemplateName() {
      return templateName;
    }
  }

  @BeforeEach
  void setUp() {
    testEmailSender = new TestEmailSender(emailService, SENDER_EMAIL, SUBJECT, TEMPLATE_NAME);
  }

  @Test
  void sendEmail_ShouldCallEmailServiceWithCorrectParameters() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("username", "John Doe");
    variables.put("activationCode", "ABC123");

    ArgumentCaptor<String> senderCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<String> recipientCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<String> subjectCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<Map<String, Object>> variablesCaptor = ArgumentCaptor.forClass(Map.class);

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService, times(1))
        .sendTemplateMessage(
            senderCaptor.capture(),
            recipientCaptor.capture(),
            subjectCaptor.capture(),
            templateCaptor.capture(),
            variablesCaptor.capture());

    assertEquals(SENDER_EMAIL, senderCaptor.getValue());
    assertEquals(RECIPIENT_EMAIL, recipientCaptor.getValue());
    assertEquals(SUBJECT, subjectCaptor.getValue());
    assertEquals(TEMPLATE_NAME, templateCaptor.getValue());
    assertEquals(variables, variablesCaptor.getValue());
  }

  @Test
  void sendEmail_ShouldPassVariablesCorrectly() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("key1", "value1");
    variables.put("key2", 42);
    variables.put("key3", true);

    ArgumentCaptor<Map<String, Object>> variablesCaptor = ArgumentCaptor.forClass(Map.class);

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService)
        .sendTemplateMessage(
            anyString(), anyString(), anyString(), anyString(), variablesCaptor.capture());

    Map<String, Object> capturedVariables = variablesCaptor.getValue();
    assertEquals("value1", capturedVariables.get("key1"));
    assertEquals(42, capturedVariables.get("key2"));
    assertEquals(true, capturedVariables.get("key3"));
  }

  @Test
  void sendEmail_WithEmptyVariables_ShouldCallEmailService() throws MessagingException {
    // Given
    Map<String, Object> emptyVariables = new HashMap<>();

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, emptyVariables);

    // Then
    verify(emailService, times(1))
        .sendTemplateMessage(
            eq(SENDER_EMAIL),
            eq(RECIPIENT_EMAIL),
            eq(SUBJECT),
            eq(TEMPLATE_NAME),
            eq(emptyVariables));
  }

  @Test
  void sendEmail_ShouldUseGetSenderMethod() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService)
        .sendTemplateMessage(eq(SENDER_EMAIL), anyString(), anyString(), anyString(), anyMap());
  }

  @Test
  void sendEmail_ShouldUseGetSubjectMethod() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService)
        .sendTemplateMessage(anyString(), anyString(), eq(SUBJECT), anyString(), anyMap());
  }

  @Test
  void sendEmail_ShouldUseGetTemplateNameMethod() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService)
        .sendTemplateMessage(anyString(), anyString(), anyString(), eq(TEMPLATE_NAME), anyMap());
  }

  @Test
  void sendEmail_WhenEmailServiceThrowsException_ShouldPropagateException()
      throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    doThrow(new MessagingException("Email sending failed"))
        .when(emailService)
        .sendTemplateMessage(anyString(), anyString(), anyString(), anyString(), anyMap());

    // When & Then
    MessagingException exception =
        assertThrows(
            MessagingException.class, () -> testEmailSender.sendEmail(RECIPIENT_EMAIL, variables));

    assertEquals("Email sending failed", exception.getMessage());
    verify(emailService, times(1))
        .sendTemplateMessage(anyString(), anyString(), anyString(), anyString(), anyMap());
  }

  @Test
  void sendEmail_ShouldCallEmailServiceExactlyOnce() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService, times(1))
        .sendTemplateMessage(anyString(), anyString(), anyString(), anyString(), anyMap());
    verifyNoMoreInteractions(emailService);
  }

  @Test
  void sendEmail_WithComplexVariables_ShouldPassThemCorrectly() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("user", Map.of("name", "John", "age", 30));
    variables.put("items", java.util.List.of("item1", "item2", "item3"));
    variables.put("timestamp", System.currentTimeMillis());

    ArgumentCaptor<Map<String, Object>> variablesCaptor = ArgumentCaptor.forClass(Map.class);

    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService)
        .sendTemplateMessage(
            anyString(), anyString(), anyString(), anyString(), variablesCaptor.capture());

    Map<String, Object> capturedVariables = variablesCaptor.getValue();
    assertTrue(capturedVariables.containsKey("user"));
    assertTrue(capturedVariables.containsKey("items"));
    assertTrue(capturedVariables.containsKey("timestamp"));
  }

  @Test
  void multipleInstances_ShouldUseDifferentConfiguration() throws MessagingException {
    // Given
    TestEmailSender sender1 =
        new TestEmailSender(emailService, "sender1@test.com", "Subject 1", "template1");
    TestEmailSender sender2 =
        new TestEmailSender(emailService, "sender2@test.com", "Subject 2", "template2");

    Map<String, Object> variables = new HashMap<>();

    // When
    sender1.sendEmail(RECIPIENT_EMAIL, variables);
    sender2.sendEmail(RECIPIENT_EMAIL, variables);

    // Then
    verify(emailService)
        .sendTemplateMessage(
            eq("sender1@test.com"),
            eq(RECIPIENT_EMAIL),
            eq("Subject 1"),
            eq("template1"),
            eq(variables));

    verify(emailService)
        .sendTemplateMessage(
            eq("sender2@test.com"),
            eq(RECIPIENT_EMAIL),
            eq("Subject 2"),
            eq("template2"),
            eq(variables));
  }

  @Test
  void sendEmail_WithNullRecipient_ShouldStillCallEmailService() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();

    // When
    testEmailSender.sendEmail(null, variables);

    // Then
    verify(emailService, times(1))
        .sendTemplateMessage(
            eq(SENDER_EMAIL),
            ArgumentMatchers.<String>isNull(),
            eq(SUBJECT),
            eq(TEMPLATE_NAME),
            eq(variables));
  }

  @Test
  void sendEmail_WithNullVariables_ShouldStillCallEmailService() throws MessagingException {
    // When
    testEmailSender.sendEmail(RECIPIENT_EMAIL, null);

    // Then
    verify(emailService, times(1))
        .sendTemplateMessage(
            eq(SENDER_EMAIL),
            eq(RECIPIENT_EMAIL),
            eq(SUBJECT),
            eq(TEMPLATE_NAME),
            ArgumentMatchers.<Map<String, Object>>isNull());
  }

  @Test
  void concreteImplementation_ShouldOverrideAllAbstractMethods() {
    // Then
    assertNotNull(testEmailSender.getSender());
    assertNotNull(testEmailSender.getSubject());
    assertNotNull(testEmailSender.getTemplateName());
  }

  @Test
  void concreteImplementation_ShouldReturnCorrectValues() {
    // Then
    assertEquals(SENDER_EMAIL, testEmailSender.getSender());
    assertEquals(SUBJECT, testEmailSender.getSubject());
    assertEquals(TEMPLATE_NAME, testEmailSender.getTemplateName());
  }

  @Test
  void sendEmail_WithDifferentRecipients_ShouldPassCorrectRecipient() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    String recipient1 = "user1@example.com";
    String recipient2 = "user2@example.com";

    // When
    testEmailSender.sendEmail(recipient1, variables);
    testEmailSender.sendEmail(recipient2, variables);

    // Then
    verify(emailService)
        .sendTemplateMessage(
            eq(SENDER_EMAIL), eq(recipient1), eq(SUBJECT), eq(TEMPLATE_NAME), eq(variables));

    verify(emailService)
        .sendTemplateMessage(
            eq(SENDER_EMAIL), eq(recipient2), eq(SUBJECT), eq(TEMPLATE_NAME), eq(variables));
  }

  @Test
  void baseEmailSender_ShouldAcceptEmailServiceInConstructor() {
    // Then - verifies that @RequiredArgsConstructor works correctly
    assertNotNull(testEmailSender);

    // Verify that a new instance can be created with valid EmailService
    TestEmailSender newSender =
        new TestEmailSender(emailService, SENDER_EMAIL, SUBJECT, TEMPLATE_NAME);
    assertNotNull(newSender);
  }

  @Test
  void baseEmailSender_WithNullEmailService_ShouldThrowExceptionWhenUsed() {
    // Given
    TestEmailSender senderWithNullService =
        new TestEmailSender(null, SENDER_EMAIL, SUBJECT, TEMPLATE_NAME);
    Map<String, Object> variables = new HashMap<>();

    // When & Then - NullPointerException should be thrown when trying to use the null service
    assertThrows(
        NullPointerException.class,
        () -> senderWithNullService.sendEmail(RECIPIENT_EMAIL, variables));
  }
}
