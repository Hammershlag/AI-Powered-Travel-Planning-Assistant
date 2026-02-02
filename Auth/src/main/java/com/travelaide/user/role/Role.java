package com.travelaide.user.role;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "roles")
@Schema(name = "Role", description = "Role entity")
public class Role {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Schema(name = "roleId", description = "Role ID", example = "1")
  private Long roleId;

  @Schema(name = "name", description = "Name of the role", example = "USER")
  private String name;
}
