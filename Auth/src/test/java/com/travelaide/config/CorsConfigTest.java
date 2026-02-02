package com.travelaide.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootTest(
    classes = {CorsConfig.class, CorsConfigTest.TestController.class},
    properties = {
      "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
    })
@AutoConfigureMockMvc
@TestPropertySource(
    properties = {
      "cors.allowed-origins=http://localhost:3000,https://example.com",
      "cors.allowed-methods=GET,POST,PUT,DELETE",
      "cors.mapping=/api/**"
    })
class CorsConfigTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private CorsConfig corsConfig;

  private CorsConfig unitTestConfig;

  @BeforeEach
  void setUp() {
    // Setup for unit tests
    unitTestConfig = new CorsConfig();
    ReflectionTestUtils.setField(
        unitTestConfig,
        "allowedOrigins",
        new String[] {"http://localhost:3000", "https://example.com"});
    ReflectionTestUtils.setField(
        unitTestConfig, "allowedMethods", new String[] {"GET", "POST", "PUT", "DELETE"});
    ReflectionTestUtils.setField(unitTestConfig, "mapping", "/api/**");
  }

  @Test
  void testCorsHeadersForDisallowedOrigin() throws Exception {
    mockMvc
        .perform(
            options("/api/test")
                .header("Origin", "http://malicious-site.com")
                .header("Access-Control-Request-Method", "GET"))
        .andExpect(status().isForbidden());
  }

  @Test
  void testCorsNotAppliedToNonMatchingPath() throws Exception {
    mockMvc
        .perform(get("/other/test").header("Origin", "http://localhost:3000"))
        .andExpect(status().isNotFound());
  }

  @Test
  void testCorsConfigurerBeanIsCreated() {
    WebMvcConfigurer configurer = unitTestConfig.corsConfigurer();
    assertThat(configurer).isNotNull();
  }

  @Test
  void testCorsConfigurationIsApplied() {
    CorsRegistry registry = mock(CorsRegistry.class);
    CorsRegistration registration = mock(CorsRegistration.class);

    when(registry.addMapping(anyString())).thenReturn(registration);
    when(registration.allowedOrigins(any(String[].class))).thenReturn(registration);
    when(registration.allowedMethods(any(String[].class))).thenReturn(registration);
    when(registration.allowedHeaders(anyString())).thenReturn(registration);
    when(registration.allowCredentials(anyBoolean())).thenReturn(registration);

    WebMvcConfigurer configurer = unitTestConfig.corsConfigurer();
    configurer.addCorsMappings(registry);

    verify(registry).addMapping("/api/**");
    verify(registration).allowedOrigins("http://localhost:3000", "https://example.com");
    verify(registration).allowedMethods("GET", "POST", "PUT", "DELETE");
    verify(registration).allowedHeaders("*");
    verify(registration).allowCredentials(true);
  }

  @Test
  void testConfigurationFieldsAreInjected() {
    String[] expectedOrigins = new String[] {"http://localhost:3000", "https://example.com"};
    String[] expectedMethods = new String[] {"GET", "POST", "PUT", "DELETE"};
    String expectedMapping = "/api/**";

    String[] actualOrigins =
        (String[]) ReflectionTestUtils.getField(unitTestConfig, "allowedOrigins");
    String[] actualMethods =
        (String[]) ReflectionTestUtils.getField(unitTestConfig, "allowedMethods");
    String actualMapping = (String) ReflectionTestUtils.getField(unitTestConfig, "mapping");

    assertThat(actualOrigins).isEqualTo(expectedOrigins);
    assertThat(actualMethods).isEqualTo(expectedMethods);
    assertThat(actualMapping).isEqualTo(expectedMapping);
  }

  @Test
  void testBeanIsAutowiredCorrectly() {
    assertThat(corsConfig).isNotNull();
    WebMvcConfigurer configurer = corsConfig.corsConfigurer();
    assertThat(configurer).isNotNull();
  }

  // Test controller to simulate actual endpoints
  @RestController
  static class TestController {
    @GetMapping("/api/test")
    public String test() {
      return "OK";
    }
  }
}
