package com.travelaide.email;

import jakarta.mail.MessagingException;
import org.thymeleaf.context.Context;

import java.util.Map;

public interface EmailService {
  void sendSimpleMessage(String from, String to, String subject, String text);

  void sendTemplateMessage(
      String from, String to, String subject, String templateName, Context context)
      throws MessagingException;

  void sendTemplateMessage(
      String from, String to, String subject, String templateName, Map<String, Object> variables)
      throws MessagingException;
}
