package com.travelaide.config;

import com.travelaide.auth.apikey.ServiceAuthenticationFilter;
import com.travelaide.config.jwt.JwtAuthenticationEntryPoint;
import com.travelaide.config.jwt.JwtAuthenticationFilter;
import com.travelaide.config.permissions.AuthorizationFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

  @Autowired private JwtAuthenticationEntryPoint authenticationEntryPoint;

  @Autowired private JwtAuthenticationFilter authenticationFilter;

  @Autowired private ServiceAuthenticationFilter serviceAuthenticationFilter;

  @Autowired private AuthorizationFacade authFacade;

  @Bean
  public static PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(11);
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http.csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(
            (authorize) -> {

              authorize.requestMatchers("/swagger-ui/**").access(authFacade.hasRole("SWAGGER"));
              authorize.requestMatchers("/v3/api-docs/**").access(authFacade.hasRole("SWAGGER"));
              authorize.requestMatchers("/v3/api-docs").access(authFacade.hasRole("SWAGGER"));
              authorize.requestMatchers("/swagger-ui.html").access(authFacade.hasRole("SWAGGER"));

              authorize.requestMatchers("/api/auth/**").permitAll();
              authorize.requestMatchers("/api/admin/**").permitAll();

              authorize.requestMatchers("/img/**", "/css/**", "/js/**").permitAll();

              authorize.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
              authorize.anyRequest().authenticated();
            })
        .cors(Customizer.withDefaults())
        .httpBasic(Customizer.withDefaults());

    http.exceptionHandling(
        exception -> exception.authenticationEntryPoint(authenticationEntryPoint));

    http.addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);
    http.addFilterAfter(serviceAuthenticationFilter, JwtAuthenticationFilter.class);

    return http.build();
  }

  @Bean
  @Primary
  public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
      throws Exception {
    return configuration.getAuthenticationManager();
  }
}
