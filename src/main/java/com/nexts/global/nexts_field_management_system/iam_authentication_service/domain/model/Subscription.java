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
@Table(name = "iam_subscriptions", schema = "iam")
public class Subscription {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "tenant_id")
  private Tenant tenant;

  @ManyToOne
  @JoinColumn(name = "plan_id")
  private Plan plan;

  @Column(name = "status")
  private String status;

  @Column(name = "trial_expires_at")
  private LocalDateTime trialExpiresAt;

  @Column(name = "subscribed_at")
  private LocalDateTime subscribedAt;

  @Column(name = "expires_at")
  private LocalDateTime expiresAt;

  @Column(name = "current_usage", columnDefinition = "jsonb")
  private String currentUsage;

  @Column(name = "metadata", columnDefinition = "jsonb")
  private String metadata;

  // Getters, setters, constructors
}