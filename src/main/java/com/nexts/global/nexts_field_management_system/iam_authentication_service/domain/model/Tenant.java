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
@Table(name = "iam_tenants", schema = "iam")
public class Tenant {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(unique = true, nullable = false)
  private String code;

  @Column(name = "display_name")
  private String displayName;

  @Column(name = "logo_url")
  private String logoUrl;

  @Column(name = "theme_color")
  private String themeColor;

  @Column(unique = true)
  private String domain;

  @Column(name = "allowed_email_domains")
  private String[] allowedEmailDomains;

  @Column(name = "plan")
  private String plan;

  @Column(name = "trial_expires_at")
  private LocalDateTime trialExpiresAt;

  @Column(name = "subscription_expires_at")
  private LocalDateTime subscriptionExpiresAt;

  @Column(name = "is_trial")
  private Boolean isTrial;

  @Column(name = "timezone")
  private String timezone;

  @Column(name = "language")
  private String language;

  @Column(name = "status")
  private String status;

  @Version
  private Integer version;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

}