package com.travelaide.auth.apikey;

import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class RateLimitingService {

  @Value("${service-auth.rate-limiting.cleanup-interval-ms:300000}")
  private long cleanupIntervalMs;

  @Value("${service-auth.rate-limiting.max-cache-size:1000}")
  private int maxCacheSize;

  private final Map<String, RateLimiter> perMinuteLimiters = new ConcurrentHashMap<>();
  private final Map<String, RateLimiter> perHourLimiters = new ConcurrentHashMap<>();

  public boolean isAllowed(ServiceAuthenticationKey serviceKey, String clientIp) {
    String key = serviceKey.getServiceName() + ":" + clientIp;

    RateLimiter minuteLimiter =
        perMinuteLimiters.computeIfAbsent(
            key, k -> RateLimiter.create(serviceKey.getRateLimitPerMinute() / 60.0));

    if (!minuteLimiter.tryAcquire()) {
      log.warn(
          "Rate limit exceeded (per-minute) for service: {} from IP: {}",
          serviceKey.getServiceName(),
          clientIp);
      return false;
    }

    RateLimiter hourLimiter =
        perHourLimiters.computeIfAbsent(
            key, k -> RateLimiter.create(serviceKey.getRateLimitPerHour() / 3600.0));

    if (!hourLimiter.tryAcquire()) {
      log.warn(
          "Rate limit exceeded (per-hour) for service: {} from IP: {}",
          serviceKey.getServiceName(),
          clientIp);
      return false;
    }

    return true;
  }

  @Scheduled(fixedRateString = "${service-auth.rate-limiting.cleanup-interval-ms:300000}")
  public void cleanupLimiters() {
    if (perMinuteLimiters.size() > maxCacheSize) {
      log.info("Clearing per-minute rate limiters cache (size: {})", perMinuteLimiters.size());
      perMinuteLimiters.clear();
    }
    if (perHourLimiters.size() > maxCacheSize) {
      log.info("Clearing per-hour rate limiters cache (size: {})", perHourLimiters.size());
      perHourLimiters.clear();
    }
  }
}
