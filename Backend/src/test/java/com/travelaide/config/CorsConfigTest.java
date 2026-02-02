package com.travelaide.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootTest(classes = CorsConfig.class)
@TestPropertySource(
    properties = {
      "cors.allowed-origins=http://localhost:3000,http://localhost:4200",
      "cors.allowed-methods=GET,POST,PUT,DELETE",
      "cors.mapping=/api/**"
    })
class CorsConfigTest {

  @Autowired private ApplicationContext applicationContext;

  @Autowired private WebMvcConfigurer corsConfigurer;

  @Test
  void shouldCreateWebMvcConfigurerBean() {
    assertThat(corsConfigurer).isNotNull();
  }

  @Test
  void shouldLoadCorsConfigBean() {
    CorsConfig config = applicationContext.getBean(CorsConfig.class);
    assertThat(config).isNotNull();
  }

  @Test
  void shouldHaveSingletonScope() {
    WebMvcConfigurer configurer1 = applicationContext.getBean(WebMvcConfigurer.class);
    WebMvcConfigurer configurer2 = applicationContext.getBean(WebMvcConfigurer.class);

    assertThat(configurer1).isSameAs(configurer2);
  }
}

@RestController
@RequestMapping("/api")
class CorsConfigTestController {

  @GetMapping("/test")
  public String getTest() {
    return "OK";
  }

  @PostMapping("/test")
  public String postTest() {
    return "OK";
  }

  @PutMapping("/test")
  public String putTest() {
    return "OK";
  }

  @DeleteMapping("/test")
  public String deleteTest() {
    return "OK";
  }
}
