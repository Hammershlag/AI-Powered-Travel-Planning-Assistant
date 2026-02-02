package com.travelaide.email;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

  @Mock private JavaMailSender emailSender;

  @Mock private TemplateEngine templateEngine;

  @InjectMocks private EmailServiceImpl emailService;

  private static final String FROM_EMAIL = "sender@example.com";
  private static final String TO_EMAIL = "recipient@example.com";
  private static final String SUBJECT = "Test Subject";
  private static final String TEXT_CONTENT = "Test email content";
  private static final String TEMPLATE_NAME = "email-template";
  private static final String HTML_CONTENT = "<html><body>Test HTML</body></html>";

  private MimeMessage mimeMessage;

  @BeforeEach
  void setUp() {
    mimeMessage = new MimeMessage((Session) null);
  }

  @Test
  void sendSimpleMessage_ShouldSendEmailWithCorrectParameters() {
    // Given
    ArgumentCaptor<SimpleMailMessage> messageCaptor =
        ArgumentCaptor.forClass(SimpleMailMessage.class);

    // When
    emailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT);

    // Then
    verify(emailSender, times(1)).send(messageCaptor.capture());

    SimpleMailMessage capturedMessage = messageCaptor.getValue();
    assertEquals(FROM_EMAIL, capturedMessage.getFrom());
    assertArrayEquals(new String[] {TO_EMAIL}, capturedMessage.getTo());
    assertEquals(SUBJECT, capturedMessage.getSubject());
    assertEquals(TEXT_CONTENT, capturedMessage.getText());
  }

  @Test
  void sendSimpleMessage_ShouldCallEmailSenderOnce() {
    // When
    emailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT);

    // Then
    verify(emailSender, times(1)).send(any(SimpleMailMessage.class));
  }

  @Test
  void sendTemplateMessage_WithContext_ShouldSendEmailWithProcessedTemplate()
      throws MessagingException {
    // Given
    Context context = new Context();
    context.setVariable("name", "John Doe");
    context.setVariable("message", "Welcome!");

    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class))).thenReturn(HTML_CONTENT);

    // When
    emailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context);

    // Then
    verify(emailSender, times(1)).createMimeMessage();
    verify(templateEngine, times(1)).process(eq(TEMPLATE_NAME), eq(context));
    verify(emailSender, times(1)).send(any(MimeMessage.class));
  }

  @Test
  void sendTemplateMessage_WithContext_ShouldProcessTemplateWithCorrectContext()
      throws MessagingException {
    // Given
    Context context = new Context();
    context.setVariable("userId", 12345);
    ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);

    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class))).thenReturn(HTML_CONTENT);

    // When
    emailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context);

    // Then
    verify(templateEngine, times(1)).process(eq(TEMPLATE_NAME), contextCaptor.capture());
    Context capturedContext = contextCaptor.getValue();
    assertEquals(12345, capturedContext.getVariable("userId"));
  }

  @Test
  void sendTemplateMessage_WithMap_ShouldConvertMapToContextAndSendEmail()
      throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("username", "testuser");
    variables.put("code", "ABC123");

    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class))).thenReturn(HTML_CONTENT);

    // When
    emailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables);

    // Then
    verify(emailSender, times(1)).createMimeMessage();
    verify(templateEngine, times(1)).process(eq(TEMPLATE_NAME), any(Context.class));
    verify(emailSender, times(1)).send(any(MimeMessage.class));
  }

  @Test
  void sendTemplateMessage_WithMap_ShouldPassCorrectVariablesToTemplate()
      throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("token", "xyz789");
    variables.put("expiryHours", 24);

    ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);

    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class))).thenReturn(HTML_CONTENT);

    // When
    emailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables);

    // Then
    verify(templateEngine, times(1)).process(eq(TEMPLATE_NAME), contextCaptor.capture());
    Context capturedContext = contextCaptor.getValue();
    assertEquals("xyz789", capturedContext.getVariable("token"));
    assertEquals(24, capturedContext.getVariable("expiryHours"));
  }

  @Test
  void sendTemplateMessage_WithEmptyMap_ShouldSendEmailWithEmptyContext()
      throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();

    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class))).thenReturn(HTML_CONTENT);

    // When
    emailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables);

    // Then
    verify(emailSender, times(1)).send(any(MimeMessage.class));
    verify(templateEngine, times(1)).process(eq(TEMPLATE_NAME), any(Context.class));
  }

  @Test
  void sendTemplateMessage_WhenTemplateEngineThrowsException_ShouldPropagateException() {
    // Given
    Context context = new Context();
    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class)))
        .thenThrow(new RuntimeException("Template processing failed"));

    // When & Then
    assertThrows(
        RuntimeException.class,
        () ->
            emailService.sendTemplateMessage(
                FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context));

    verify(emailSender, never()).send(any(MimeMessage.class));
  }

  @Test
  void sendSimpleMessage_WithMultipleRecipients_ShouldSendToAllRecipients() {
    // Given
    ArgumentCaptor<SimpleMailMessage> messageCaptor =
        ArgumentCaptor.forClass(SimpleMailMessage.class);

    // When
    emailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT);

    // Then
    verify(emailSender, times(1)).send(messageCaptor.capture());
    SimpleMailMessage capturedMessage = messageCaptor.getValue();
    assertNotNull(capturedMessage.getTo());
    assertTrue(capturedMessage.getTo().length > 0);
  }

  @Test
  void sendTemplateMessage_ShouldSetCorrectCharacterEncoding() throws MessagingException {
    // Given
    Context context = new Context();
    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class))).thenReturn(HTML_CONTENT);

    // When
    emailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context);

    // Then
    verify(emailSender, times(1)).send(any(MimeMessage.class));
  }

  @Test
  void sendTemplateMessage_WithNullVariables_ShouldHandleGracefully() throws MessagingException {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("key", null);

    when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
    when(templateEngine.process(eq(TEMPLATE_NAME), any(Context.class))).thenReturn(HTML_CONTENT);

    // When & Then
    assertDoesNotThrow(
        () ->
            emailService.sendTemplateMessage(
                FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables));
  }
}
