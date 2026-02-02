package com.travelaide.admin;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelaide.auth.apikey.RateLimitingService;
import com.travelaide.auth.apikey.ServiceKeyAuthenticationService;
import com.travelaide.config.jwt.JwtAuthenticationFilter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ServiceAuthManagementRestController.class)
@WithMockUser(roles = "ADMIN")
class ServiceAuthManagementRestControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ServiceKeyAuthenticationService authService;

  @MockitoBean private Clock clock;

  @MockitoBean private RateLimitingService rateLimitingService;

  @MockitoBean private JwtAuthenticationFilter jwtAuthenticationFilter;

  @Autowired private ObjectMapper objectMapper;

  @BeforeEach
  void setupClock() {
    Clock fixedClock = Clock.fixed(Instant.parse("2025-08-06T12:00:00Z"), ZoneId.of("UTC"));
    when(clock.instant()).thenReturn(fixedClock.instant());
    when(clock.getZone()).thenReturn(fixedClock.getZone());
  }

  @Test
  void generateAuthKey_shouldReturnKey() throws Exception {
    AuthKeyGenerationRequest request =
        new AuthKeyGenerationRequest("billing", "Payment service", 5, Set.of("10.0.0.1"));

    when(authService.generateAuthenticationKey(any(), any(), any(), any())).thenReturn("abc123");

    mockMvc
        .perform(
            post("/api/admin/service-auth/generate")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk());
  }

  @Test
  void addAllowedIp_shouldUpdateIps() throws Exception {
    Set<String> ips = Set.of("10.0.0.5");

    mockMvc
        .perform(
            post("/api/admin/service-auth/billing/ips")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(ips)))
        .andExpect(status().isOk());
  }

  @Test
  void setAllowedIps_shouldReplaceIps() throws Exception {
    Set<String> ips = Set.of("192.168.1.1", "192.168.1.2");

    mockMvc
        .perform(
            put("/api/admin/service-auth/billing/ips")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(ips)))
        .andExpect(status().isOk());
  }

  @Test
  void removeAllowedIp_shouldRemoveSingleIp() throws Exception {
    mockMvc
        .perform(delete("/api/admin/service-auth/billing/ips/10.0.0.2").with(csrf()))
        .andExpect(status().isOk());
  }

  @Test
  void getAllowedIps_shouldReturnIps() throws Exception {
    when(authService.getAllowedIpsForService("billing")).thenReturn(Set.of("1.1.1.1", "2.2.2.2"));

    mockMvc.perform(get("/api/admin/service-auth/billing/ips")).andExpect(status().isOk());
  }
}
