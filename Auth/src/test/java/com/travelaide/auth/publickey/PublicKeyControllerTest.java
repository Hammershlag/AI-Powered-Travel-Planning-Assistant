package com.travelaide.auth.publickey;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.travelaide.config.jwt.JwtTokenProvider;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class PublicKeyControllerTest {

  @Mock private JwtTokenProvider jwtTokenProvider;

  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    // create a fixed clock so LocalDateTime.now(clock) is deterministic
    Clock clock = Clock.fixed(Instant.parse("2025-01-01T00:00:00Z"), ZoneId.of("UTC"));

    PublicKeyController controller = new PublicKeyController(jwtTokenProvider, clock);
    mvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void getPublicKey_shouldReturnOk() throws Exception {
    when(jwtTokenProvider.getCurrentPublicKey()).thenReturn("pubkey");
    when(jwtTokenProvider.getCurrentKeyId()).thenReturn("kid-1");
    when(jwtTokenProvider.getCurrentAlgorithm()).thenReturn("RS256");
    LocalDateTime fixedNow =
        LocalDateTime.ofInstant(Instant.parse("2025-01-01T00:00:00Z"), ZoneId.of("UTC"));
    when(jwtTokenProvider.getKeyExpirationTime()).thenReturn(fixedNow.plusDays(1));

    mvc.perform(get("/api/auth/public-key")).andExpect(status().isOk());

    verify(jwtTokenProvider, times(1)).getCurrentPublicKey();
  }

  @Test
  void getJwks_shouldReturnOk() throws Exception {
    when(jwtTokenProvider.getJwks()).thenReturn(null);
    mvc.perform(get("/api/auth/jwks")).andExpect(status().isOk());
    verify(jwtTokenProvider, times(1)).getJwks();
  }
}
