package com.travelaide.auth.apikey;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;

@Component
@Slf4j
public class ServiceAuthenticationFilter extends OncePerRequestFilter {

  @Value("${service-auth.header-name:X-Auth-Key}")
  private String authKeyHeader;

  @Autowired private ServiceKeyAuthenticationService authService;

  @Autowired private RateLimitingService rateLimitingService;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String authKey = request.getHeader(authKeyHeader);
    String clientIp = getClientIpAddress(request);

    if (authKey != null && !authKey.isEmpty()) {
      if (authService.validateAuthenticationKey(authKey, clientIp)) {
        ServiceAuthenticationKey serviceKey = authService.getServiceByAuthKey(authKey);

        if (serviceKey != null) {
          if (!rateLimitingService.isAllowed(serviceKey, clientIp)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Rate limit exceeded");
            return;
          }

          Collection<SimpleGrantedAuthority> authorities =
              Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE"));

          ServiceAuthenticationToken authentication =
              new ServiceAuthenticationToken(serviceKey.getServiceName(), authorities);
          authentication.setDetails(serviceKey);

          SecurityContextHolder.getContext().setAuthentication(authentication);

          log.debug("Authenticated service: {} from IP: {}", serviceKey.getServiceName(), clientIp);
        }
      } else {
        log.warn("Invalid authentication key from IP: {}", clientIp);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.getWriter().write("Invalid authentication key");
        return;
      }
    }

    filterChain.doFilter(request, response);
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

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return !path.startsWith("/auth/public-key") && !path.startsWith("/auth/jwks");
  }
}
