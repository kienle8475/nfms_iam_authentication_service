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
@Table(name = "staff_project_assignments", schema = "iam")
public class AuthStaffProjectAssignment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "staff_user_id")
  private AuthStaffUser staffUser;

  @ManyToOne
  @JoinColumn(name = "project_id")
  private roject project;

  @ManyToOne
  @JoinColumn(name = "assigned_by")
  private User assignedBy;

  @ManyToOne
  @JoinColumn(name = "tenant_id")
  private Tenant tenant;

  @Column(name = "assigned_at")
  private LocalDateTime assignedAt;

  @Column(name = "start_date")
  private LocalDate startDate;

  @Column(name = "end_date")
  private LocalDate endDate;

  @Column(name = "status")
  private String status;

  @Column(name = "role_in_project")
  private String roleInProject;

  @Column(name = "note")
  private String note;

  @Column(name = "metadata", columnDefinition = "jsonb")
  private String metadata;

  @Column(name = "deleted_at")
  private LocalDateTime deletedAt;
}