package com.travelaide.config.jwt;

import com.travelaide.cookie.CookieHelper;
import com.travelaide.cookie.CookieType;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtTokenProvider jwtTokenProvider;
  private final CookieHelper cookieHelper;

  @SneakyThrows
  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain) {

    String requestPath = request.getRequestURI();
    if ("/api/auth/login".equals(requestPath)
        || "/api/auth/register".equals(requestPath)
        || "/api/auth/refresh/token".equals(requestPath)
        || requestPath.contains("/api/auth/validate/new-user")
        || "/api/auth/public-key".contains(requestPath)
        || "/api/auth/jwks".equals(requestPath)
        || requestPath.contains("/img/")) {
      filterChain.doFilter(request, response);
      return;
    }
    Optional<String> tokenOpt =
        cookieHelper
            .getCookie(request, CookieType.ACCESS_TOKEN)
            .map(Cookie::getValue)
            .filter(StringUtils::hasText);
    if (tokenOpt.isEmpty()) {
      throw new AuthenticationException("JWT token not found");
    }
    String token = tokenOpt.get();
    if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
      String email = jwtTokenProvider.getEmail(token);
      List<String> roles = jwtTokenProvider.getRoles(token);

      List<GrantedAuthority> authorities =
          roles.stream()
              .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
              .map(SimpleGrantedAuthority::new)
              .collect(Collectors.toList());

      UsernamePasswordAuthenticationToken authentication =
          new UsernamePasswordAuthenticationToken(email, null, authorities);

      authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
      SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    filterChain.doFilter(request, response);
  }
}
