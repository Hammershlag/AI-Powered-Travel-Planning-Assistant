package com.travelaide.config.jwt;

import com.travelaide.cookie.CookieHelper;
import com.travelaide.cookie.CookieType;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import com.travelaide.security.CustomAuthenticationToken;
import com.travelaide.security.CustomUserDetails;
import com.travelaide.user.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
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
  private final UserService userService;

  @SneakyThrows
  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain) {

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
      String id = jwtTokenProvider.getUserId(token);
      String email = jwtTokenProvider.getEmail(token);
      String name = jwtTokenProvider.getName(token);
      String language = jwtTokenProvider.getLanguage(token);
      List<String> roles = jwtTokenProvider.getRoles(token);

      userService.addIfNotExists(id, email);

      List<GrantedAuthority> authorities =
          roles.stream()
              .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
              .map(SimpleGrantedAuthority::new)
              .collect(Collectors.toList());

      CustomUserDetails customUserDetails =
          new CustomUserDetails(id, email, "", authorities, name, language);
      CustomAuthenticationToken authentication = new CustomAuthenticationToken(customUserDetails);

      authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
      SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    filterChain.doFilter(request, response);
  }
}
