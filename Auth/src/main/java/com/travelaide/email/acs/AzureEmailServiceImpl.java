package com.travelaide.email.acs;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.models.EmailMessage;
import com.azure.communication.email.models.EmailSendResult;
import com.azure.core.exception.AzureException;
import com.azure.core.util.polling.PollResponse;
import com.azure.core.util.polling.SyncPoller;
import com.travelaide.email.EmailService;
import jakarta.mail.MessagingException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@Profile("dev")
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(
    name = "azure.communication.email.enabled",
    havingValue = "true",
    matchIfMissing = true)
public class AzureEmailServiceImpl implements EmailService {

  private final EmailClient emailClient;
  private final TemplateEngine templateEngine;
  private final AzureEmailProperties properties;

  @Override
  public void sendSimpleMessage(String from, String to, String subject, String text) {
    log.info("Sending simple email from {} to {} with subject '{}'", from, to, subject);

    String senderAddress = properties.getSenderAddress();

    EmailMessage emailMessage =
        new EmailMessage()
            .setSenderAddress(senderAddress)
            .setToRecipients(to)
            .setSubject(subject)
            .setBodyPlainText(text);

    sendWithRetry(emailMessage);
  }

  @Override
  public void sendTemplateMessage(
      String from, String to, String subject, String templateName, Context context)
      throws MessagingException {
    log.info(
        "Sending template email from {} to {} with subject '{}' using template '{}'",
        from,
        to,
        subject,
        templateName);

    try {
      String senderAddress = properties.getSenderAddress();

      String htmlContent = templateEngine.process(templateName, context);

      String plainText = htmlContent.replaceAll("<[^>]*>", "").trim();

      EmailMessage emailMessage =
          new EmailMessage()
              .setSenderAddress(senderAddress)
              .setToRecipients(to)
              .setSubject(subject)
              .setBodyPlainText(plainText)
              .setBodyHtml(htmlContent);

      if (properties.getSenderDisplayName() != null
          && !properties.getSenderDisplayName().isEmpty()) {
        log.debug("Using sender display name: {}", properties.getSenderDisplayName());
      }

      sendWithRetry(emailMessage);

    } catch (Exception e) {
      log.error("Failed to send template email", e);
      throw new MessagingException("Failed to send email via Azure Communication Services", e);
    }
  }

  @Override
  public void sendTemplateMessage(
      String from, String to, String subject, String templateName, Map<String, Object> variables)
      throws MessagingException {
    Context context = new Context();
    context.setVariables(variables);
    sendTemplateMessage(from, to, subject, templateName, context);
  }

  private void sendWithRetry(EmailMessage emailMessage) {
    int attempts = 0;
    int maxRetries = properties.getMaxRetries();
    long retryDelay = properties.getRetryDelayMs();

    while (attempts <= maxRetries) {
      try {
        // Use polling
        SyncPoller<EmailSendResult, EmailSendResult> poller = emailClient.beginSend(emailMessage);

        log.debug("Sending email, attempt {}/{}", attempts + 1, maxRetries + 1);

        // Wait for completion
        PollResponse<EmailSendResult> response = poller.waitForCompletion();
        EmailSendResult result = response.getValue();

        log.info(
            "Email sent successfully. Message ID: {}, Status: {}",
            result.getId(),
            result.getStatus());

        return;

      } catch (AzureException e) {
        attempts++;

        if (attempts > maxRetries) {
          log.error("Failed to send email after {} attempts", attempts, e);
          throw new RuntimeException("Failed to send email via Azure Communication Services", e);
        }

        log.warn(
            "Failed to send email (attempt {}/{}): {}. Retrying in {}ms...",
            attempts,
            maxRetries + 1,
            e.getMessage(),
            retryDelay);

        try {
          Thread.sleep(retryDelay);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw new RuntimeException("Email sending interrupted", ie);
        }

      } catch (Exception e) {
        log.error("Unexpected error sending email", e);
        throw new RuntimeException(
            "Unexpected error sending email via Azure Communication Services", e);
      }
    }
  }
}
