package com.travelaide.auth.apikey;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RateLimitingServiceTest {

  private RateLimitingService service;

  @BeforeEach
  void setUp() {
    service = new RateLimitingService();
  }

  @Test
  void isAllowed_happyPath() {
    ServiceAuthenticationKey key =
        ServiceAuthenticationKey.builder()
            .serviceName("svc")
            .rateLimitPerMinute(60)
            .rateLimitPerHour(3600)
            .build();

    boolean allowed = service.isAllowed(key, "1.2.3.4");
    assertThat(allowed).isTrue();
  }

  @Test
  void isAllowed_perMinuteExceeded() {
    ServiceAuthenticationKey key =
        ServiceAuthenticationKey.builder()
            .serviceName("svc")
            .rateLimitPerMinute(1)
            .rateLimitPerHour(3600)
            .build();

    boolean first = service.isAllowed(key, "1.2.3.4");
    boolean second = service.isAllowed(key, "1.2.3.4");

    assertThat(first).isTrue();
    assertThat(second).isFalse();
  }

  @Test
  void cleanupLimiters_clearsWhenOverMax() throws Exception {
    // set maxCacheSize to 1
    Field maxCacheField = RateLimitingService.class.getDeclaredField("maxCacheSize");
    maxCacheField.setAccessible(true);
    maxCacheField.setInt(service, 1);

    // call isAllowed for two different keys to populate maps
    ServiceAuthenticationKey k1 =
        ServiceAuthenticationKey.builder()
            .serviceName("s1")
            .rateLimitPerMinute(60)
            .rateLimitPerHour(3600)
            .build();
    ServiceAuthenticationKey k2 =
        ServiceAuthenticationKey.builder()
            .serviceName("s2")
            .rateLimitPerMinute(60)
            .rateLimitPerHour(3600)
            .build();

    service.isAllowed(k1, "1.1.1.1");
    service.isAllowed(k2, "2.2.2.2");

    // ensure maps have entries
    Field perMinuteField = RateLimitingService.class.getDeclaredField("perMinuteLimiters");
    perMinuteField.setAccessible(true);
    Map<?, ?> perMinute = (Map<?, ?>) perMinuteField.get(service);

    assertThat(perMinute.size()).isGreaterThanOrEqualTo(2);

    service.cleanupLimiters();

    assertThat(perMinute.size()).isEqualTo(0);
  }
}
