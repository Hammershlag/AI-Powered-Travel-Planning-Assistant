package com.travelaide.activation.token;

import com.travelaide.email.BaseEmailSender;
import com.travelaide.email.EmailService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ActivationEmailSender extends BaseEmailSender {

  public ActivationEmailSender(EmailService emailService) {
    super(emailService);
  }

  @Value("${travelaide.name}")
  private String companyName;

  @Value("${travelaide.support-email}")
  private String supportEmail;

  @Value("${travelaide.no-reply-email}")
  private String noReplyEmail;

  public void sendActivationMail(String to, String name, String activationLink)
      throws MessagingException {
    Map<String, Object> variables =
        Map.of(
            "userName", name,
            "activationLink", activationLink,
            "userEmail", to,
            "companyName", companyName,
            "supportEmail", supportEmail);
    sendEmail(to, variables);
  }

  @Override
  protected String getSender() {
    return noReplyEmail;
  }

  @Override
  protected String getSubject() {
    return "Activation Link for Your Account";
  }

  @Override
  protected String getTemplateName() {
    return "activation-email";
  }
}
