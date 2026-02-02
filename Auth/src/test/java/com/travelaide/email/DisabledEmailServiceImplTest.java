package com.travelaide.email;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.thymeleaf.context.Context;

class DisabledEmailServiceImplTest {

  private DisabledEmailServiceImpl disabledEmailService;
  private ListAppender<ILoggingEvent> logAppender;
  private Logger logger;

  private static final String FROM_EMAIL = "sender@example.com";
  private static final String TO_EMAIL = "recipient@example.com";
  private static final String SUBJECT = "Test Subject";
  private static final String TEXT_CONTENT = "Test email content";
  private static final String TEMPLATE_NAME = "email-template";

  @BeforeEach
  void setUp() {
    disabledEmailService = new DisabledEmailServiceImpl();

    // Setup log capturing
    logger = (Logger) LoggerFactory.getLogger(DisabledEmailServiceImpl.class);
    logAppender = new ListAppender<>();
    logAppender.start();
    logger.addAppender(logAppender);
  }

  @AfterEach
  void tearDown() {
    logger.detachAppender(logAppender);
  }

  @Test
  void sendSimpleMessage_ShouldLogWarningMessage() {
    // When
    disabledEmailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(1, logsList.size());

    ILoggingEvent logEvent = logsList.get(0);
    assertEquals(Level.WARN, logEvent.getLevel());
    assertTrue(logEvent.getMessage().contains("Email sending is disabled"));
  }

  @Test
  void sendSimpleMessage_ShouldLogCorrectEmailDetails() {
    // When
    disabledEmailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    ILoggingEvent logEvent = logsList.get(0);
    String formattedMessage = logEvent.getFormattedMessage();

    assertTrue(formattedMessage.contains(FROM_EMAIL));
    assertTrue(formattedMessage.contains(TO_EMAIL));
    assertTrue(formattedMessage.contains(SUBJECT));
    assertTrue(formattedMessage.contains(TEXT_CONTENT));
  }

  @Test
  void sendSimpleMessage_ShouldNotThrowException() {
    // When & Then
    assertDoesNotThrow(
        () -> disabledEmailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT));
  }

  @Test
  void sendTemplateMessage_WithContext_ShouldLogWarningMessage() {
    // Given
    Context context = new Context();
    context.setVariable("name", "John Doe");

    // When
    disabledEmailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(1, logsList.size());

    ILoggingEvent logEvent = logsList.get(0);
    assertEquals(Level.WARN, logEvent.getLevel());
    assertTrue(logEvent.getMessage().contains("Email sending is disabled"));
  }

  @Test
  void sendTemplateMessage_WithContext_ShouldLogTemplateDetails() {
    // Given
    Context context = new Context();
    context.setVariable("userId", 12345);

    // When
    disabledEmailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    ILoggingEvent logEvent = logsList.get(0);
    String formattedMessage = logEvent.getFormattedMessage();

    assertTrue(formattedMessage.contains(FROM_EMAIL));
    assertTrue(formattedMessage.contains(TO_EMAIL));
    assertTrue(formattedMessage.contains(SUBJECT));
    assertTrue(formattedMessage.contains(TEMPLATE_NAME));
    assertTrue(formattedMessage.contains("Context"));
  }

  @Test
  void sendTemplateMessage_WithContext_ShouldNotThrowException() {
    // Given
    Context context = new Context();

    // When & Then
    assertDoesNotThrow(
        () ->
            disabledEmailService.sendTemplateMessage(
                FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context));
  }

  @Test
  void sendTemplateMessage_WithMap_ShouldLogWarningMessage() {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("username", "testuser");
    variables.put("code", "ABC123");

    // When
    disabledEmailService.sendTemplateMessage(
        FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(1, logsList.size());

    ILoggingEvent logEvent = logsList.get(0);
    assertEquals(Level.WARN, logEvent.getLevel());
    assertTrue(logEvent.getMessage().contains("Email sending is disabled"));
  }

  @Test
  void sendTemplateMessage_WithMap_ShouldLogVariableDetails() {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("token", "xyz789");
    variables.put("expiryHours", 24);

    // When
    disabledEmailService.sendTemplateMessage(
        FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    ILoggingEvent logEvent = logsList.get(0);
    String formattedMessage = logEvent.getFormattedMessage();

    assertTrue(formattedMessage.contains(FROM_EMAIL));
    assertTrue(formattedMessage.contains(TO_EMAIL));
    assertTrue(formattedMessage.contains(SUBJECT));
    assertTrue(formattedMessage.contains(TEMPLATE_NAME));
    assertTrue(formattedMessage.contains("variables"));
  }

  @Test
  void sendTemplateMessage_WithMap_ShouldNotThrowException() {
    // Given
    Map<String, Object> variables = new HashMap<>();

    // When & Then
    assertDoesNotThrow(
        () ->
            disabledEmailService.sendTemplateMessage(
                FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables));
  }

  @Test
  void sendTemplateMessage_WithEmptyMap_ShouldLogWarning() {
    // Given
    Map<String, Object> variables = new HashMap<>();

    // When
    disabledEmailService.sendTemplateMessage(
        FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(1, logsList.size());
    assertEquals(Level.WARN, logsList.get(0).getLevel());
  }

  @Test
  void sendTemplateMessage_WithNullContext_ShouldNotThrowException() {
    // When & Then
    assertDoesNotThrow(
        () ->
            disabledEmailService.sendTemplateMessage(
                FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, (Context) null));
  }

  @Test
  void sendTemplateMessage_WithNullMap_ShouldNotThrowException() {
    // When & Then
    assertDoesNotThrow(
        () ->
            disabledEmailService.sendTemplateMessage(
                FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, (Map<String, Object>) null));
  }

  @Test
  void sendSimpleMessage_WithNullValues_ShouldLogWithoutErrors() {
    // When
    disabledEmailService.sendSimpleMessage(null, null, null, null);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(1, logsList.size());
    assertEquals(Level.WARN, logsList.get(0).getLevel());
  }

  @Test
  void sendSimpleMessage_WithEmptyStrings_ShouldLogCorrectly() {
    // When
    disabledEmailService.sendSimpleMessage("", "", "", "");

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(1, logsList.size());
    assertEquals(Level.WARN, logsList.get(0).getLevel());
  }

  @Test
  void sendTemplateMessage_WithComplexVariables_ShouldLogWithoutErrors() {
    // Given
    Map<String, Object> variables = new HashMap<>();
    variables.put("list", List.of("item1", "item2", "item3"));
    variables.put("nestedMap", Map.of("key1", "value1", "key2", "value2"));
    variables.put("number", 12345);

    // When & Then
    assertDoesNotThrow(
        () ->
            disabledEmailService.sendTemplateMessage(
                FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables));

    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(1, logsList.size());
    assertEquals(Level.WARN, logsList.get(0).getLevel());
  }

  @Test
  void multipleCalls_ShouldLogEachCall() {
    // When
    disabledEmailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT);
    disabledEmailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, "Another Subject", "Another Text");

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(2, logsList.size());
    assertEquals(Level.WARN, logsList.get(0).getLevel());
    assertEquals(Level.WARN, logsList.get(1).getLevel());
  }

  @Test
  void allMethods_ShouldLogAtWarnLevel() {
    // Given
    Context context = new Context();
    Map<String, Object> variables = new HashMap<>();

    // When
    disabledEmailService.sendSimpleMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEXT_CONTENT);
    disabledEmailService.sendTemplateMessage(FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, context);
    disabledEmailService.sendTemplateMessage(
        FROM_EMAIL, TO_EMAIL, SUBJECT, TEMPLATE_NAME, variables);

    // Then
    List<ILoggingEvent> logsList = logAppender.list;
    assertEquals(3, logsList.size());
    assertTrue(logsList.stream().allMatch(log -> log.getLevel() == Level.WARN));
  }
}
