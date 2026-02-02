package com.travelaide.email.acs;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.models.EmailSendResult;
import com.azure.core.exception.AzureException;
import com.azure.core.util.polling.PollResponse;
import com.azure.core.util.polling.SyncPoller;
import jakarta.mail.MessagingException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@ExtendWith(MockitoExtension.class)
class AzureEmailServiceImplTest {

  @Mock private EmailClient emailClient;

  @Mock private TemplateEngine templateEngine;

  @Mock private SyncPoller<EmailSendResult, EmailSendResult> poller;

  @Mock private PollResponse<EmailSendResult> pollResponse;

  @Mock private EmailSendResult sendResult;

  private AzureEmailProperties properties;

  private AzureEmailServiceImpl service;

  @BeforeEach
  void setUp() {
    properties = new AzureEmailProperties();
    properties.setSenderAddress("sender@example.com");
    service = new AzureEmailServiceImpl(emailClient, templateEngine, properties);
  }

  @Test
  void sendSimpleMessage_success_invokesEmailClient() {
    when(emailClient.beginSend(any())).thenReturn(poller);
    when(poller.waitForCompletion()).thenReturn(pollResponse);
    when(pollResponse.getValue()).thenReturn(sendResult);

    assertDoesNotThrow(
        () -> service.sendSimpleMessage("from@other.com", "to@other.com", "subj", "body"));

    ArgumentCaptor<com.azure.communication.email.models.EmailMessage> captor =
        ArgumentCaptor.forClass(com.azure.communication.email.models.EmailMessage.class);
    verify(emailClient, times(1)).beginSend(captor.capture());

    com.azure.communication.email.models.EmailMessage sent = captor.getValue();
    assertEquals(properties.getSenderAddress(), sent.getSenderAddress());
    assertTrue(
        sent.getToRecipients().stream().anyMatch(a -> a.getAddress().equals("to@other.com")));
    assertEquals("subj", sent.getSubject());
    assertEquals("body", sent.getBodyPlainText());
  }

  @Test
  void sendSimpleMessage_retries_thenSucceeds() {
    properties.setMaxRetries(1);
    properties.setRetryDelayMs(1);

    when(emailClient.beginSend(any()))
        .thenThrow(new AzureException("transient fail") {})
        .thenReturn(poller);

    when(poller.waitForCompletion()).thenReturn(pollResponse);
    when(pollResponse.getValue()).thenReturn(sendResult);

    assertDoesNotThrow(
        () -> service.sendSimpleMessage("from@other.com", "to@other.com", "subj", "body"));

    verify(emailClient, times(2)).beginSend(any());
  }

  @Test
  void sendSimpleMessage_exceedsRetries_throwsRuntimeException() {
    properties.setMaxRetries(0);
    properties.setRetryDelayMs(1);

    when(emailClient.beginSend(any())).thenThrow(new AzureException("fatal") {});

    RuntimeException e =
        assertThrows(
            RuntimeException.class,
            () -> service.sendSimpleMessage("from@other.com", "to@other.com", "subj", "body"));

    assertTrue(e.getMessage().toLowerCase().contains("failed to send email"));
    verify(emailClient, atLeast(1)).beginSend(any());
  }

  @Test
  void sendTemplateMessage_processError_throwsMessagingException() {
    when(templateEngine.process(anyString(), any(Context.class)))
        .thenThrow(new RuntimeException("tpl"));

    MessagingException ex =
        assertThrows(
            MessagingException.class,
            () ->
                service.sendTemplateMessage(
                    "from@other.com", "to@other.com", "subj", "tplName", new Context()));

    assertTrue(ex.getMessage().toLowerCase().contains("failed to send email"));
    verify(templateEngine, times(1)).process(eq("tplName"), any(Context.class));
  }

  @Test
  void sendTemplateMessage_mapVariant_sendsEmail() {
    when(templateEngine.process(eq("tplName"), any(Context.class))).thenReturn("<p>Hello</p>");
    when(emailClient.beginSend(any())).thenReturn(poller);
    when(poller.waitForCompletion()).thenReturn(pollResponse);
    when(pollResponse.getValue()).thenReturn(sendResult);

    Map<String, Object> vars = new HashMap<>();
    vars.put("k", "v");

    assertDoesNotThrow(
        () ->
            service.sendTemplateMessage("from@other.com", "to@other.com", "subj", "tplName", vars));

    verify(templateEngine, times(1)).process(eq("tplName"), any(Context.class));
    verify(emailClient, times(1)).beginSend(any());
  }
}
