package com.travelaide.activation.token;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Table(name = "activation_tokens")
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivationToken {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String token;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false)
  private LocalDateTime expirationDate;
}
