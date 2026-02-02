package com.travelaide.security;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
public class SecurityContextStrategyConfig {

  @Value("${app.graph.thread-pool-size:20}")
  private int threadPoolSize;

  @PostConstruct
  public void init() {
    SecurityContextHolder.setStrategyName(SecurityContextHolder.MODE_INHERITABLETHREADLOCAL);
  }

  @Bean
  public ExecutorService graphExecutorService() {
    ExecutorService base = Executors.newFixedThreadPool(threadPoolSize);
    return new DelegatingSecurityContextExecutorService(base);
  }
}
