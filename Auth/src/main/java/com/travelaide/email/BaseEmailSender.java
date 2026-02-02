package com.travelaide.email;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public abstract class BaseEmailSender {

  protected final EmailService emailService;

  protected abstract String getSender();

  protected abstract String getSubject();

  protected abstract String getTemplateName();

  public void sendEmail(String to, Map<String, Object> variables) throws MessagingException {
    emailService.sendTemplateMessage(getSender(), to, getSubject(), getTemplateName(), variables);
  }
}
