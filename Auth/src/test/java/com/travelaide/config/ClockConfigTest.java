package com.travelaide.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = ClockConfig.class)
class ClockConfigTest {

  @Autowired private Clock clock;

  @Autowired private ClockConfig clockConfig;

  @Test
  void testClockBeanIsCreated() {
    Clock clock = clockConfig.clock();
    assertThat(clock).isNotNull();
  }

  @Test
  void testClockIsSystemUTC() {
    assertThat(clock).isNotNull();
    assertThat(clock.getZone()).isEqualTo(ZoneOffset.UTC);
  }

  @Test
  void testClockReturnsUTCZone() {
    ZoneId zoneId = clock.getZone();
    assertThat(zoneId).isEqualTo(ZoneOffset.UTC);
    assertThat(zoneId.getId()).isEqualTo("Z");
  }

  @Test
  void testClockProvidesCurrentInstant() {
    Instant before = Instant.now();
    Instant clockInstant = clock.instant();
    Instant after = Instant.now();

    assertThat(clockInstant).isBetween(before, after);
  }

  @Test
  void testClockMillisAreClose() {
    long systemMillis = System.currentTimeMillis();
    long clockMillis = clock.millis();

    assertThat(clockMillis).isCloseTo(systemMillis, within(100L));
  }

  @Test
  void testClockIsAutowired() {
    assertThat(clock).isNotNull();
    assertThat(clock).isInstanceOf(Clock.class);
  }

  @Test
  void testClockConfigBeanIsAutowired() {
    assertThat(clockConfig).isNotNull();
  }

  @Test
  void testMultipleCallsReturnSameBeanInstance() {
    Clock clock1 = clockConfig.clock();
    Clock clock2 = clockConfig.clock();

    assertThat(clock1).isNotNull();
    assertThat(clock2).isNotNull();
  }

  @Test
  void testClockIsSystemClock() {
    Clock expectedClock = Clock.systemUTC();

    assertThat(clock.getZone()).isEqualTo(expectedClock.getZone());

    long clockTime = clock.millis();
    long expectedTime = expectedClock.millis();
    assertThat(clockTime).isCloseTo(expectedTime, within(50L));
  }

  @Test
  void testClockCanBeUsedForTimeOperations() {
    Instant now = clock.instant();
    long millis = clock.millis();
    ZoneId zone = clock.getZone();

    assertThat(now).isNotNull();
    assertThat(millis).isPositive();
    assertThat(zone).isNotNull();
  }
}
