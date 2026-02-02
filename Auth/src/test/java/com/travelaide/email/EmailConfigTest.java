package com.travelaide.email;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Properties;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.context.TestPropertySource;

class EmailConfigTest {

  @Nested
  @SpringBootTest(classes = EmailConfig.class)
  @TestPropertySource(
      properties = {
        "spring.mail.host=smtp.test.com",
        "spring.mail.port=587",
        "spring.mail.username=test@test.com",
        "spring.mail.password=testpassword",
        "spring.mail.properties.mail.smtp.auth=true",
        "spring.mail.properties.mail.smtp.starttls.enable=true",
        "spring.mail.protocol=smtp",
        "spring.mail.debug=false"
      })
  class DefaultConfigurationTest {

    @Autowired private JavaMailSender javaMailSender;

    @Test
    void javaMailSender_ShouldBeCreated() {
      assertNotNull(javaMailSender);
      assertInstanceOf(JavaMailSenderImpl.class, javaMailSender);
    }

    @Test
    void javaMailSender_ShouldHaveCorrectHost() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("smtp.test.com", mailSender.getHost());
    }

    @Test
    void javaMailSender_ShouldHaveCorrectPort() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals(587, mailSender.getPort());
    }

    @Test
    void javaMailSender_ShouldHaveCorrectUsername() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("test@test.com", mailSender.getUsername());
    }

    @Test
    void javaMailSender_ShouldHaveCorrectPassword() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("testpassword", mailSender.getPassword());
    }

    @Test
    void javaMailSender_ShouldHaveCorrectProtocol() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals("smtp", props.get("mail.transport.protocol"));
    }

    @Test
    void javaMailSender_ShouldHaveAuthEnabled() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(true, props.get("mail.smtp.auth"));
    }

    @Test
    void javaMailSender_ShouldHaveStartTlsEnabled() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(true, props.get("mail.smtp.starttls.enable"));
    }

    @Test
    void javaMailSender_ShouldHaveDebugDisabled() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(false, props.get("mail.debug"));
    }

    @Test
    void javaMailSender_ShouldHaveAllRequiredProperties() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();

      assertTrue(props.containsKey("mail.transport.protocol"));
      assertTrue(props.containsKey("mail.smtp.auth"));
      assertTrue(props.containsKey("mail.smtp.starttls.enable"));
      assertTrue(props.containsKey("mail.debug"));
    }
  }

  @Nested
  @SpringBootTest(classes = EmailConfig.class)
  @TestPropertySource(
      properties = {
        "spring.mail.host=smtp.gmail.com",
        "spring.mail.port=465",
        "spring.mail.username=gmail@test.com",
        "spring.mail.password=gmailpass",
        "spring.mail.properties.mail.smtp.auth=false",
        "spring.mail.properties.mail.smtp.starttls.enable=false",
        "spring.mail.protocol=smtps",
        "spring.mail.debug=true"
      })
  class CustomConfigurationTest {

    @Autowired private JavaMailSender javaMailSender;

    @Test
    void javaMailSender_ShouldUseCustomHost() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("smtp.gmail.com", mailSender.getHost());
    }

    @Test
    void javaMailSender_ShouldUseCustomPort() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals(465, mailSender.getPort());
    }

    @Test
    void javaMailSender_ShouldUseCustomUsername() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("gmail@test.com", mailSender.getUsername());
    }

    @Test
    void javaMailSender_ShouldUseCustomPassword() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("gmailpass", mailSender.getPassword());
    }

    @Test
    void javaMailSender_ShouldUseSmtpsProtocol() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals("smtps", props.get("mail.transport.protocol"));
    }

    @Test
    void javaMailSender_ShouldHaveAuthDisabled() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(false, props.get("mail.smtp.auth"));
    }

    @Test
    void javaMailSender_ShouldHaveStartTlsDisabled() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(false, props.get("mail.smtp.starttls.enable"));
    }

    @Test
    void javaMailSender_ShouldHaveDebugEnabled() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(true, props.get("mail.debug"));
    }
  }

  @Nested
  @SpringBootTest(classes = EmailConfig.class)
  @TestPropertySource(
      properties = {
        "spring.mail.host=smtp.minimal.com",
        // Using default values for other properties
      })
  class DefaultValuesTest {

    @Autowired private JavaMailSender javaMailSender;

    @Test
    void javaMailSender_ShouldUseDefaultPort() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals(587, mailSender.getPort());
    }

    @Test
    void javaMailSender_ShouldUseEmptyUsernameByDefault() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("", mailSender.getUsername());
    }

    @Test
    void javaMailSender_ShouldUseEmptyPasswordByDefault() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      assertEquals("", mailSender.getPassword());
    }

    @Test
    void javaMailSender_ShouldUseDefaultProtocol() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals("smtp", props.get("mail.transport.protocol"));
    }

    @Test
    void javaMailSender_ShouldHaveAuthEnabledByDefault() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(true, props.get("mail.smtp.auth"));
    }

    @Test
    void javaMailSender_ShouldHaveStartTlsEnabledByDefault() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(true, props.get("mail.smtp.starttls.enable"));
    }

    @Test
    void javaMailSender_ShouldHaveDebugDisabledByDefault() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();
      assertEquals(false, props.get("mail.debug"));
    }
  }

  @Nested
  @SpringBootTest(classes = EmailConfig.class)
  @TestPropertySource(
      properties = {
        "spring.mail.host=smtp.office365.com",
        "spring.mail.port=25",
        "spring.mail.username=office@test.com",
        "spring.mail.password=officepass"
      })
  class Office365ConfigurationTest {

    @Autowired private JavaMailSender javaMailSender;

    @Test
    void javaMailSender_ShouldConfigureForOffice365() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;

      assertEquals("smtp.office365.com", mailSender.getHost());
      assertEquals(25, mailSender.getPort());
      assertEquals("office@test.com", mailSender.getUsername());
      assertEquals("officepass", mailSender.getPassword());
    }

    @Test
    void javaMailSender_ShouldHaveCorrectMailProperties() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();

      assertNotNull(props);
      assertEquals(4, props.size());
    }
  }

  @Nested
  @SpringBootTest(classes = EmailConfig.class)
  @TestPropertySource(
      properties = {
        "spring.mail.host=smtp.aws.com",
        "spring.mail.port=2587",
        "spring.mail.username=aws@test.com",
        "spring.mail.password=awspass",
        "spring.mail.properties.mail.smtp.auth=true",
        "spring.mail.properties.mail.smtp.starttls.enable=true"
      })
  class AmazonSESConfigurationTest {

    @Autowired private JavaMailSender javaMailSender;

    @Test
    void javaMailSender_ShouldConfigureForAmazonSES() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;

      assertEquals("smtp.aws.com", mailSender.getHost());
      assertEquals(2587, mailSender.getPort());
      assertEquals("aws@test.com", mailSender.getUsername());
      assertEquals("awspass", mailSender.getPassword());
    }

    @Test
    void javaMailSender_ShouldHaveSecureConfiguration() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();

      assertEquals(true, props.get("mail.smtp.auth"));
      assertEquals(true, props.get("mail.smtp.starttls.enable"));
    }
  }

  @Nested
  @SpringBootTest(classes = EmailConfig.class)
  @TestPropertySource(
      properties = {
        "spring.mail.host=localhost",
        "spring.mail.port=1025",
        "spring.mail.properties.mail.smtp.auth=false",
        "spring.mail.properties.mail.smtp.starttls.enable=false",
        "spring.mail.debug=true"
      })
  class LocalDevelopmentConfigurationTest {

    @Autowired private JavaMailSender javaMailSender;

    @Test
    void javaMailSender_ShouldConfigureForLocalDevelopment() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;

      assertEquals("localhost", mailSender.getHost());
      assertEquals(1025, mailSender.getPort());
    }

    @Test
    void javaMailSender_ShouldDisableAuthForLocalhost() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();

      assertEquals(false, props.get("mail.smtp.auth"));
      assertEquals(false, props.get("mail.smtp.starttls.enable"));
    }

    @Test
    void javaMailSender_ShouldEnableDebugForDevelopment() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;
      Properties props = mailSender.getJavaMailProperties();

      assertEquals(true, props.get("mail.debug"));
    }
  }

  @Nested
  @SpringBootTest(classes = EmailConfig.class)
  @TestPropertySource(
      properties = {
        "spring.mail.host=smtp.test.com",
        "spring.mail.port=587",
        "spring.mail.username=",
        "spring.mail.password="
      })
  class EmptyCredentialsTest {

    @Autowired private JavaMailSender javaMailSender;

    @Test
    void javaMailSender_ShouldHandleEmptyCredentials() {
      JavaMailSenderImpl mailSender = (JavaMailSenderImpl) javaMailSender;

      assertEquals("", mailSender.getUsername());
      assertEquals("", mailSender.getPassword());
      assertNotNull(mailSender);
    }
  }
}
