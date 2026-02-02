package com.travelaide.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.util.Map;

@Service
@Slf4j
@Profile("!dev")
@ConditionalOnProperty(name = "travelaide.email.enabled", havingValue = "false")
public class DisabledEmailServiceImpl implements EmailService {

  @Override
  public void sendSimpleMessage(String from, String to, String subject, String text) {
    log.warn(
        "Email sending is disabled. Attempted to send email from {} to {} with subject '{}'. Message: {}",
        from,
        to,
        subject,
        text);
  }

  @Override
  public void sendTemplateMessage(
      String from, String to, String subject, String templateName, Context context) {
    log.warn(
        "Email sending is disabled. Attempted to send template email from {} to {} with subject '{}' using template '{}'. Context: {}",
        from,
        to,
        subject,
        templateName,
        context);
  }

  @Override
  public void sendTemplateMessage(
      String from, String to, String subject, String templateName, Map<String, Object> variables) {
    log.warn(
        "Email sending is disabled. Attempted to send template email from {} to {} with subject '{}' using template '{}' and variables: {}",
        from,
        to,
        subject,
        templateName,
        variables);
  }
}
