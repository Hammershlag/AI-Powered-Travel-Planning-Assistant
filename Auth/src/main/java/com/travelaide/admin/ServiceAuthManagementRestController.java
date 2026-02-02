package com.travelaide.admin;

import com.travelaide.auth.apikey.ServiceAuthenticationKey;
import com.travelaide.auth.apikey.ServiceKeyAuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/api/admin/service-auth")
@RequiredArgsConstructor
public class ServiceAuthManagementRestController {

  private final ServiceKeyAuthenticationService authService;
  private final Clock clock;

  @GetMapping("/services")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<List<ServiceAuthenticationKey>> getAllServices() {
    var services = authService.getAllActiveServices();
    return ResponseEntity.ok(services);
  }

  @PostMapping("/generate")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<AuthKeyGenerationResponse> generateAuthKey(
      @RequestBody AuthKeyGenerationRequest request) {

    LocalDateTime expiresAt =
        request.getExpiresInDays() != null
            ? LocalDateTime.now(clock).plusDays(request.getExpiresInDays())
            : null;

    String authKey =
        authService.generateAuthenticationKey(
            request.getServiceName(), request.getDescription(), expiresAt, request.getAllowedIps());

    return ResponseEntity.ok(
        AuthKeyGenerationResponse.builder()
            .serviceName(request.getServiceName())
            .authKey(authKey)
            .allowedIps(request.getAllowedIps())
            .message(
                "Authentication key generated successfully. Store this securely - it won't be shown again.")
            .build());
  }

  @PostMapping("/{serviceName}/ips")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<String> addAllowedIp(
      @PathVariable String serviceName, @RequestBody Set<String> ipAddresses) {

    authService.addAllowedIpToService(serviceName, ipAddresses);
    return ResponseEntity.ok("Added missing IPs to service " + serviceName);
  }

  @PutMapping("/{serviceName}/ips")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<String> setAllowedIps(
      @PathVariable String serviceName, @RequestBody Set<String> ipAddresses) {

    authService.setAllowedIpsForService(serviceName, ipAddresses);
    return ResponseEntity.ok("Updated allowed IPs for service " + serviceName);
  }

  @DeleteMapping("/{serviceName}/ips/{ipAddress}")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<String> removeAllowedIp(
      @PathVariable String serviceName, @PathVariable String ipAddress) {

    authService.removeAllowedIpFromService(serviceName, ipAddress);
    return ResponseEntity.ok("Removed IP " + ipAddress + " from service " + serviceName);
  }

  @GetMapping("/{serviceName}/ips")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<Set<String>> getAllowedIps(@PathVariable String serviceName) {
    Set<String> allowedIps = authService.getAllowedIpsForService(serviceName);
    return ResponseEntity.ok(allowedIps);
  }
}
