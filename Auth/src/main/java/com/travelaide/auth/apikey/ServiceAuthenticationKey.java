package com.travelaide.auth.apikey;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "service_credentials")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceAuthenticationKey {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "service_name", nullable = false, unique = true)
  private String serviceName;

  @Column(name = "api_key_hash", nullable = false)
  private String apiKeyHash;

  @Builder.Default
  @Column(name = "active", nullable = false)
  private boolean active = true;

  @Column(name = "description")
  private String description;

  @Builder.Default
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "service_allowed_ips", joinColumns = @JoinColumn(name = "service_key_id"))
  @Column(name = "ip_address")
  private Set<String> allowedIps = new HashSet<>();

  @CreationTimestamp
  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "last_used")
  private LocalDateTime lastUsed;

  @Column(name = "expires_at")
  private LocalDateTime expiresAt;

  @Column(name = "rate_limit_per_minute")
  private Integer rateLimitPerMinute;

  @Column(name = "rate_limit_per_hour")
  private Integer rateLimitPerHour;
}
