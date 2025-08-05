package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "iam_audit_logs", schema = "iam")
public class AuditLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "actor_user_id")
  private User actorUser;

  @Column(name = "action")
  private String action;

  @Column(name = "resource_type")
  private String resourceType;

  @Column(name = "resource_id")
  private Long resourceId;

  @Column(columnDefinition = "jsonb")
  private String payload;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

}