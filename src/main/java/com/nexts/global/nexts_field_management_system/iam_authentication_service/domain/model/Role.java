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
@Table(name = "iam_roles", schema = "iam")
public class Role {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "tenant_id")
  private Tenant tenant;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "is_global", nullable = false)
  private Boolean isGlobal;

  @Version
  private Integer version;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

}