package com.travelaide.config.permissions;

import com.travelaide.auth.apikey.RateLimitingService;
import com.travelaide.auth.apikey.ServiceAuthenticationKey;
import com.travelaide.auth.apikey.ServiceAuthenticationToken;
import com.travelaide.auth.apikey.ServiceKeyAuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collection;
import java.util.Collections;

@Component("servicePermissionEvaluator")
@Slf4j
public class ServicePermissionEvaluator {

  @Value("${service-auth.header-name:X-Auth-Key}")
  private String authKeyHeader;

  @Autowired private ServiceKeyAuthenticationService serviceKeyAuthenticationService;

  @Autowired private RateLimitingService rateLimitingService;

  public boolean isService() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication instanceof ServiceAuthenticationToken && authentication.isAuthenticated()) {
      return true;
    }

    return authenticateFromRequest();
  }

  private boolean authenticateFromRequest() {
    ServletRequestAttributes attributes =
        (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (attributes == null) {
      return false;
    }

    HttpServletRequest request = attributes.getRequest();
    String authKey = request.getHeader(authKeyHeader);
    String clientIp = getClientIpAddress(request);

    if (authKey == null || authKey.isEmpty()) {
      log.debug("No authentication key provided");
      return false;
    }

    if (!serviceKeyAuthenticationService.validateAuthenticationKey(authKey, clientIp)) {
      log.warn("Invalid authentication key from IP: {}", clientIp);
      return false;
    }

    ServiceAuthenticationKey serviceKey =
        serviceKeyAuthenticationService.getServiceByAuthKey(authKey);
    if (serviceKey == null) {
      log.warn("Service key not found for provided authentication key");
      return false;
    }

    if (!rateLimitingService.isAllowed(serviceKey, clientIp)) {
      log.warn(
          "Rate limit exceeded for service: {} from IP: {}", serviceKey.getServiceName(), clientIp);
      return false;
    }

    Collection<SimpleGrantedAuthority> authorities =
        Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE"));

    ServiceAuthenticationToken authentication =
        new ServiceAuthenticationToken(serviceKey.getServiceName(), authorities);
    authentication.setDetails(serviceKey);

    SecurityContextHolder.getContext().setAuthentication(authentication);

    log.debug("Authenticated service: {} from IP: {}", serviceKey.getServiceName(), clientIp);
    return true;
  }

  private String getClientIpAddress(HttpServletRequest request) {
    String xForwardedFor = request.getHeader("X-Forwarded-For");
    if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
      return xForwardedFor.split(",")[0].trim();
    }

    String xRealIp = request.getHeader("X-Real-IP");
    if (xRealIp != null && !xRealIp.isEmpty()) {
      return xRealIp;
    }

    return request.getRemoteAddr();
  }
}
