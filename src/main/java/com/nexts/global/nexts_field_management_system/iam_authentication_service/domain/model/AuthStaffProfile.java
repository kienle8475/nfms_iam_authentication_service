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
@Table(name = "staff_profiles", schema = "iam")
public class AuthStaffProfile {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "staff_user_id")
  private AuthStaffUser staffUser;

  @ManyToOne
  @JoinColumn(name = "tenant_id")
  private Tenant tenant;

  @Column(name = "full_name")
  private String fullName;
  @Column(name = "email")
  private String email;

  @Column(name = "date_of_birth")
  private LocalDate dateOfBirth;
  @Column(name = "gender")
  private String gender;
  @Column(name = "address")
  private String address;

  @Column(name = "avatar_url")
  private String avatarUrl;

  @Column(name = "status")
  private String status;

  @Column(name = "note")
  private String note;

  @Column(name = "identity_number")
  private String identityNumber;

  @Column(name = "identity_issued_date")
  private LocalDate identityIssuedDate;

  @Column(name = "identity_issued_place")
  private String identityIssuedPlace;

  @Column(name = "emergency_contact_name")
  private String emergencyContactName;

  @Column(name = "emergency_contact_phone")
  private String emergencyContactPhone;

  @Column(name = "bank_account_number")
  private String bankAccountNumber;

  @Column(name = "bank_name")
  private String bankName;

  @Column(name = "metadata", columnDefinition = "jsonb")
  private String metadata;

  @Column(name = "created_at")

  private LocalDateTime createdAt;
  @Column(name = "updated_at")

  private LocalDateTime updatedAt;
  @Column(name = "deleted_at")

  private LocalDateTime deletedAt;

}