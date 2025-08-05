package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "iam_api_keys", schema = "iam")
public class ApiKey {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "tenant_id")
  private Tenant tenant;

  @Column(nullable = false)
  private String name;

  @Column(name = "hashed_key", nullable = false)
  private String hashedKey;

  @Column(name = "scopes")
  private String[] scopes;

  @Column(name = "expires_at")
  private LocalDateTime expiresAt;

  @Version
  private Integer version;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "is_active")
  private Boolean isActive;

}