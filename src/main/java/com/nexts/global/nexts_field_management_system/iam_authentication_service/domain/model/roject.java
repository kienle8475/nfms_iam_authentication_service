package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model;

import jakarta.persistence.*;

import java.time.LocalDate;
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
@Table(name = "iam_projects", schema = "iam")
public class roject {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "tenant_id")
  private Tenant tenant;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String code;

  @Column(name = "client_name")
  private String clientName;

  @Column(name = "client_logo_url")
  private String clientLogoUrl;

  @Column(name = "client_code")
  private String clientCode;

  @Column(name = "client_id")
  private String clientId;

  @Column(name = "client_secret")
  private String clientSecret;

  @Column(name = "client_redirect_uri")
  private String clientRedirectUri;

  @Column(name = "app_url")
  private String appUrl;

  @Column(name = "app_name")
  private String appName;

  @Column(name = "app_logo_url")
  private String appLogoUrl;

  @Column(name = "start_date")
  private LocalDate startDate;

  @Column(name = "end_date")
  private LocalDate endDate;

  @Column(name = "status")

  @Version
  private Integer version;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @Column(name = "deleted_at")
  private LocalDateTime deletedAt;

}