package com.travelaide.activation.token;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class DailyRemoveTokensTest {

  @Test
  void removeExpiredTokens_shouldCallServiceMethodsWithCurrentTime() {
    // fixed clock so LocalDateTime is predictable
    Instant fixedInstant = Instant.parse("2024-01-01T00:00:00Z");
    Clock fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC);

    ActivationTokenService tokenService = mock(ActivationTokenService.class);

    when(tokenService.deleteUsersForExpiredTokens(any())).thenReturn(3);
    when(tokenService.removeExpiredTokens(any())).thenReturn(5);

    DailyRemoveTokens scheduler = new DailyRemoveTokens(tokenService, fixedClock);

    scheduler.removeExpiredTokens();

    LocalDateTime expectedTime = LocalDateTime.ofInstant(fixedInstant, ZoneOffset.UTC);

    verify(tokenService).deleteUsersForExpiredTokens(expectedTime);
    verify(tokenService).removeExpiredTokens(expectedTime);
  }
}
