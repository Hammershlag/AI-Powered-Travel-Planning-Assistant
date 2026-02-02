package com.travelaide.auth.apikey;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class ServiceKeyAuthenticationService {

  @Value("${service-auth.defaults.rate-limit-per-minute:60}")
  private int defaultRateLimitPerMinute;

  @Value("${service-auth.defaults.rate-limit-per-hour:1000}")
  private int defaultRateLimitPerHour;

  private final ServiceKeyAuthenticationRepository serviceKeyRepository;
  private final PasswordEncoder passwordEncoder;
  private final Clock clock;

  public List<ServiceAuthenticationKey> getAllActiveServices() {
    return serviceKeyRepository.findAll().stream()
        .filter(ServiceAuthenticationKey::isActive)
        .toList();
  }

  public String generateAuthenticationKey(
      String serviceName,
      String description,
      LocalDateTime expiresAt,
      Set<String> allowedIpAddresses) {

    byte[] randomBytes = new byte[32];
    new SecureRandom().nextBytes(randomBytes);
    String authKey = Base64.getEncoder().encodeToString(randomBytes);

    String hashedKey = passwordEncoder.encode(authKey);

    Set<String> cleanedIps = cleanIpAddresses(allowedIpAddresses);

    ServiceAuthenticationKey serviceKey =
        ServiceAuthenticationKey.builder()
            .serviceName(serviceName)
            .apiKeyHash(hashedKey)
            .description(description)
            .expiresAt(expiresAt)
            .allowedIps(cleanedIps)
            .active(true)
            .rateLimitPerMinute(defaultRateLimitPerMinute)
            .rateLimitPerHour(defaultRateLimitPerHour)
            .build();

    serviceKeyRepository.save(serviceKey);

    log.info(
        "Generated authentication key for service: {} with {} allowed IPs",
        serviceName,
        cleanedIps.size());

    return authKey;
  }

  @Transactional
  public boolean validateAuthenticationKey(String authKey, String clientIp) {
    if (authKey == null || authKey.trim().isEmpty()) {
      return false;
    }

    try {
      List<ServiceAuthenticationKey> activeKeys =
          serviceKeyRepository.findAll().stream()
              .filter(ServiceAuthenticationKey::isActive)
              .filter(
                  key ->
                      key.getExpiresAt() == null
                          || key.getExpiresAt().isAfter(LocalDateTime.now(clock)))
              .collect(Collectors.toList());

      for (ServiceAuthenticationKey serviceKey : activeKeys) {
        if (passwordEncoder.matches(authKey, serviceKey.getApiKeyHash())) {
          if (!serviceKey.getAllowedIps().isEmpty()) {
            if (!serviceKey.getAllowedIps().contains(clientIp.trim())) {
              log.warn(
                  "Authentication key valid but IP {} not in whitelist for service {}",
                  clientIp,
                  serviceKey.getServiceName());
              return false;
            }
          }

          updateLastUsed(serviceKey.getId());

          log.debug(
              "Valid authentication key used by service: {} from IP: {}",
              serviceKey.getServiceName(),
              clientIp);
          return true;
        }
      }

      log.warn("Invalid authentication key attempt from IP: {}", clientIp);
      return false;

    } catch (Exception e) {
      log.error("Error validating authentication key", e);
      return false;
    }
  }

  public void addAllowedIpToService(String serviceName, Set<String> ipAddresses) {
    ServiceAuthenticationKey serviceKey =
        serviceKeyRepository
            .findByServiceNameAndActiveTrue(serviceName)
            .orElseThrow(() -> new RuntimeException("Service not found: " + serviceName));

    Set<String> cleanedIps = cleanIpAddresses(ipAddresses);
    if (cleanedIps.isEmpty()) {
      log.warn("No valid IP addresses provided for service {}", serviceName);
      return;
    }

    Set<String> existingIps = serviceKey.getAllowedIps();
    cleanedIps.removeAll(existingIps);

    if (cleanedIps.isEmpty()) {
      log.warn("All provided IPs already allowed for service {}", serviceName);
      return;
    }

    existingIps.addAll(cleanedIps);
    serviceKeyRepository.save(serviceKey);

    log.info("Added allowed IPs {} to service {}", cleanedIps, serviceName);
  }

  public void removeAllowedIpFromService(String serviceName, String ipAddress) {
    ServiceAuthenticationKey serviceKey =
        serviceKeyRepository
            .findByServiceNameAndActiveTrue(serviceName)
            .orElseThrow(() -> new RuntimeException("Service not found: " + serviceName));

    boolean removed = serviceKey.getAllowedIps().remove(ipAddress.trim());

    if (removed) {
      serviceKeyRepository.save(serviceKey);
      log.info("Removed allowed IP {} from service {}", ipAddress, serviceName);
    } else {
      log.warn("IP address {} not found for service {}", ipAddress, serviceName);
    }
  }

  public void setAllowedIpsForService(String serviceName, Set<String> ipAddresses) {
    ServiceAuthenticationKey serviceKey =
        serviceKeyRepository
            .findByServiceNameAndActiveTrue(serviceName)
            .orElseThrow(() -> new RuntimeException("Service not found: " + serviceName));

    Set<String> cleanedIps = cleanIpAddresses(ipAddresses);
    serviceKey.setAllowedIps(cleanedIps);
    serviceKeyRepository.save(serviceKey);

    log.info("Updated allowed IPs for service {} to: {}", serviceName, cleanedIps);
  }

  public Set<String> getAllowedIpsForService(String serviceName) {
    ServiceAuthenticationKey serviceKey =
        serviceKeyRepository
            .findByServiceNameAndActiveTrue(serviceName)
            .orElseThrow(() -> new RuntimeException("Service not found: " + serviceName));

    return new HashSet<>(serviceKey.getAllowedIps());
  }

  public ServiceAuthenticationKey getServiceByAuthKey(String authKey) {
    List<ServiceAuthenticationKey> activeKeys =
        serviceKeyRepository.findAll().stream()
            .filter(ServiceAuthenticationKey::isActive)
            .filter(
                key ->
                    key.getExpiresAt() == null
                        || key.getExpiresAt().isAfter(LocalDateTime.now(clock)))
            .toList();

    for (ServiceAuthenticationKey serviceKey : activeKeys) {
      if (passwordEncoder.matches(authKey, serviceKey.getApiKeyHash())) {
        return serviceKey;
      }
    }
    return null;
  }

  private Set<String> cleanIpAddresses(Set<String> ipAddresses) {
    if (ipAddresses == null) {
      return new HashSet<>();
    }

    return ipAddresses.stream()
        .filter(Objects::nonNull)
        .map(String::trim)
        .filter(ip -> !ip.isEmpty())
        .filter(this::isValidIpAddress)
        .collect(Collectors.toSet());
  }

  private boolean isValidIpAddress(String ip) {
    if (ip == null || ip.isEmpty()) {
      return false;
    }

    // Try IPv4
    String[] ipv4Parts = ip.split("\\.");
    if (ipv4Parts.length == 4) {
      try {
        for (String part : ipv4Parts) {
          int num = Integer.parseInt(part);
          if (num < 0 || num > 255) return false;
        }
        return true;
      } catch (NumberFormatException e) {
        log.warn("Invalid IPv4 address format: {}", ip);
        return false;
      }
    }

    // Try IPv6
    String[] ipv6Parts = ip.split(":");
    if (ipv6Parts.length >= 3 && ipv6Parts.length <= 8) {
      try {
        for (String part : ipv6Parts) {
          if (part.isEmpty()) continue;
          if (part.length() > 4) return false;
          int num = Integer.parseInt(part, 16);
          if (num < 0 || num > 0xFFFF) return false;
        }
        return true;
      } catch (NumberFormatException e) {
        log.warn("Invalid IPv6 address format: {}", ip);
        return false;
      }
    }

    return false;
  }

  @Transactional
  public void updateLastUsed(Long keyId) {
    ServiceAuthenticationKey serviceKey =
        serviceKeyRepository
            .findById(keyId)
            .orElseThrow(() -> new RuntimeException("Service key not found"));

    serviceKey.setLastUsed(LocalDateTime.now(clock));
    serviceKeyRepository.save(serviceKey);
  }
}
