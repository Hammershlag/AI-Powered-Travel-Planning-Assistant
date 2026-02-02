package com.travelaide.activation.token;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyRemoveTokens {

  private final ActivationTokenService activationTokenService;
  private final Clock clock;

  @Scheduled(cron = "${scheduler.remove-expired-tokens}")
  public void removeExpiredTokens() {
    var deletedUserCount =
        activationTokenService.deleteUsersForExpiredTokens(LocalDateTime.now(clock));
    log.info("Deleted {} users with expired tokens", deletedUserCount);
    var removedCount = activationTokenService.removeExpiredTokens(LocalDateTime.now(clock));
    log.info("Removed {} expired activation tokens", removedCount);
  }
}
