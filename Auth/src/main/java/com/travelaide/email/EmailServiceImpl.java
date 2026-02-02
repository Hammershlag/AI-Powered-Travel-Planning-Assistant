package com.travelaide.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Service
@Slf4j
@ConditionalOnProperty(
    name = "travelaide.email.enabled",
    havingValue = "true",
    matchIfMissing = true)
public class EmailServiceImpl implements EmailService {

  @Autowired private JavaMailSender emailSender;

  @Autowired private TemplateEngine templateEngine;

  @Override
  public void sendSimpleMessage(String from, String to, String subject, String text) {
    log.info("Sending email from {} to {} with subject '{}'. Message: {}", from, to, subject, text);
    SimpleMailMessage message = new SimpleMailMessage();
    message.setFrom(from);
    message.setTo(to);
    message.setSubject(subject);
    message.setText(text);
    emailSender.send(message);
  }

  @Override
  public void sendTemplateMessage(
      String from, String to, String subject, String templateName, Context context)
      throws MessagingException {
    log.info(
        "Sending template email from {} to {} with subject '{}' using template '{}'. Context: {}",
        from,
        to,
        subject,
        templateName,
        context);
    MimeMessage message = emailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

    helper.setFrom(from);
    helper.setTo(to);
    helper.setSubject(subject);

    String htmlContent = templateEngine.process(templateName, context);
    helper.setText(htmlContent, true);

    emailSender.send(message);
  }

  @Override
  public void sendTemplateMessage(
      String from, String to, String subject, String templateName, Map<String, Object> variables)
      throws MessagingException {
    Context context = new Context();
    context.setVariables(variables);
    sendTemplateMessage(from, to, subject, templateName, context);
  }
}
