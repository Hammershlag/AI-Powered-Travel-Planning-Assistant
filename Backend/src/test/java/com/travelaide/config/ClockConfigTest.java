package com.travelaide.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest(classes = ClockConfig.class)
class ClockConfigTest {

  @Autowired private ApplicationContext applicationContext;

  @Autowired private Clock clock;

  @Test
  void shouldCreateClockBean() {
    assertThat(clock).isNotNull();
  }

  @Test
  void shouldBeSystemUTCClock() {
    assertThat(clock.getZone()).isEqualTo(ZoneId.of("Z"));
  }

  @Test
  void shouldReturnCurrentInstant() {
    Instant before = Instant.now();
    Instant clockInstant = clock.instant();
    Instant after = Instant.now();

    assertThat(clockInstant).isAfterOrEqualTo(before).isBeforeOrEqualTo(after);
  }

  @Test
  void shouldBeSingletonBean() {
    Clock clock1 = applicationContext.getBean(Clock.class);
    Clock clock2 = applicationContext.getBean(Clock.class);

    assertThat(clock1).isSameAs(clock2);
  }

  @Test
  void clockShouldBeOfTypeSystemClock() {
    assertThat(clock).isInstanceOf(Clock.class);
    assertThat(clock.toString()).contains("SystemClock");
  }
}
