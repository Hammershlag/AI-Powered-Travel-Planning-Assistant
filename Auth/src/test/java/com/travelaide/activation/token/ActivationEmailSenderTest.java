package com.travelaide.activation.token;

import static org.mockito.Mockito.*;

import com.travelaide.email.EmailService;
import jakarta.mail.MessagingException;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ActivationEmailSenderTest {

  private EmailService emailService;
  private ActivationEmailSender sender;

  @BeforeEach
  void setup() {
    emailService = mock(EmailService.class);

    sender = new ActivationEmailSender(emailService);

    inject(sender, "companyName", "Travelaide");
    inject(sender, "supportEmail", "support@travelaide.com");
    inject(sender, "noReplyEmail", "noreply@travelaide.com");
  }

  @Test
  void sendActivationMail_shouldPassCorrectVariablesToBaseMethod() throws MessagingException {
    String to = "john@example.com";
    String name = "John";
    String link = "https://activation/link";

    sender.sendActivationMail(to, name, link);

    Map<String, Object> expectedVars =
        Map.of(
            "userName", name,
            "activationLink", link,
            "userEmail", to,
            "companyName", "Travelaide",
            "supportEmail", "support@travelaide.com");

    verify(emailService)
        .sendTemplateMessage(
            eq("noreply@travelaide.com"),
            eq(to),
            eq("Activation Link for Your Account"),
            eq("activation-email"),
            eq(expectedVars));
  }

  @Test
  void getSender_shouldReturnNoReply() {
    assert sender.getSender().equals("noreply@travelaide.com");
  }

  @Test
  void getSubject_shouldReturnCorrectSubject() {
    assert sender.getSubject().equals("Activation Link for Your Account");
  }

  @Test
  void getTemplateName_shouldReturnCorrectTemplate() {
    assert sender.getTemplateName().equals("activation-email");
  }

  private static void inject(Object target, String fieldName, Object value) {
    try {
      var field = target.getClass().getDeclaredField(fieldName);
      field.setAccessible(true);
      field.set(target, value);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
