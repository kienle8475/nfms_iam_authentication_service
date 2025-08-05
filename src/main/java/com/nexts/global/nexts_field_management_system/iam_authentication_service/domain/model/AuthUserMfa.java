package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "auth_user_mfa", schema = "auth")
public class AuthUserMfa {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @Column(name = "type")
  private String type;

  @Column(name = "secret")
  private String secret;

  @Column(name = "is_enabled")
  private Boolean isEnabled;

  @Column(name = "created_at")
  private LocalDateTime createdAt;
}