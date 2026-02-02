package com.travelaide.langchain.preferences;

import com.travelaide.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.List;

@Data
@Entity
@Builder
@Table(
    name = "user_preferences",
    uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "type"})})
@AllArgsConstructor
@NoArgsConstructor
public class Preferences implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private PreferenceType type;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb")
  private List<Preference> preferences;
}
